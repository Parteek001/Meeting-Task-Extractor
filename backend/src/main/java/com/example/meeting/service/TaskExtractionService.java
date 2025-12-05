package com.example.meeting.service;

import com.example.meeting.model.Task;
import com.example.meeting.model.TeamMember;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TaskExtractionService {

    // basic lists for heuristics
    private final String[] actionVerbs = {"fix","implement","design","update","write","create","optimize","test","deploy","review","document","prepare","investigate"};
    private final String[] priorities = {"critical","high","medium","low","urgent"};

    /**
     * Extract tasks from transcript text given team members.
     * Rule-based: split by sentences, look for action verbs, deadlines, priorities, assignments
     */
    public List<Task> extractTasks(String transcript, TeamMember[] members) {
        List<Task> tasks = new ArrayList<>();
        if (transcript == null || transcript.isBlank()) return tasks;

        // Split into sentences (rough)
        String[] sentences = transcript.split("(?<=[.!?\\n])\\s+");

        for (String s : sentences) {
            String lower = s.toLowerCase();

            // skip tiny sentences
            if (lower.length() < 20) continue;

            // find an action verb
            Optional<String> verb = Arrays.stream(actionVerbs).filter(lower::contains).findFirst();
            if (verb.isEmpty()) continue; // not a task-like sentence

            Task t = new Task();
            // Title: first verb + phrase
            t.setTitle(buildTitleFromSentence(s, verb.get()));

            // description: the whole sentence trimmed
            t.setDescription(s.trim());

            // assignedTo: try to match a team member name in sentence
            String assigned = findAssignedMember(s, members);
            t.setAssignedTo(assigned == null ? "" : assigned);

            // deadline: simple regex for dates/keywords
            t.setDeadline(findDeadline(s));

            // priority:
            t.setPriority(findPriority(s));

            // dependency: try to detect "depends on" or "after task #"
            t.setDependency(findDependency(s));

            // reason: try capture why (because / since / as)
            t.setReason(findReason(s));

            tasks.add(t);
        }

        // If tasks detected but not assigned, try assign by heuristics (skills match)
        for (Task t : tasks) {
            if ((t.getAssignedTo() == null || t.getAssignedTo().isBlank()) && members != null) {
                String pick = pickBestMemberForTask(t, members);
                t.setAssignedTo(pick);
            }
        }

        return tasks;
    }

    private String buildTitleFromSentence(String s, String verb) {
        // take first 5-7 words after verb
        String lower = s.toLowerCase();
        int idx = lower.indexOf(verb);
        if (idx < 0) return s.length() > 40 ? s.substring(0,40) : s;
        String after = s.substring(idx);
        String[] words = after.split("\\s+");
        StringBuilder b = new StringBuilder();
        int take = Math.min(words.length, 6);
        for (int i=0;i<take;i++){
            b.append(words[i]).append(" ");
        }
        String title = b.toString().trim();
        if (title.length()>60) title = title.substring(0,60);
        return capitalize(title);
    }

    private String capitalize(String s){
        if (s==null || s.isBlank()) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }

    private String findAssignedMember(String s, TeamMember[] members) {
        if (members==null) return null;
        for (TeamMember m : members) {
            if (m == null || m.getName()==null) continue;
            String name = m.getName().toLowerCase();
            if (s.toLowerCase().contains(name)) return m.getName();
        }
        // phrases like "can you, can someone" - skip
        return null;
    }

    private String findDeadline(String s) {
        // basic checks. Expand as needed.
        String lower = s.toLowerCase();
        if (lower.contains("tomorrow")) return "Tomorrow";
        if (lower.contains("next monday")) return "Next Monday";
        if (lower.contains("end of this week") || lower.contains("this week")) return "End of this week";
        if (lower.contains("friday")) return "Friday";
        if (lower.contains("wednesday")) return "Wednesday";
        // dates dd/mm/yyyy or 2nd December
        Pattern p = Pattern.compile("(\\d{1,2}(st|nd|rd|th)?\\s+[A-Za-z]+)|(\\d{1,2}[\\-/]\\d{1,2}(?:[\\-/]\\d{2,4})?)");
        Matcher m = p.matcher(s);
        if (m.find()) return m.group();
        return "";
    }

    private String findPriority(String s) {
        for (String p : priorities) {
            if (s.toLowerCase().contains(p)) {
                return capitalize(p);
            }
        }
        // infer: if contains 'blocking' or 'critical bug' -> Critical/High
        if (s.toLowerCase().contains("blocking") || s.toLowerCase().contains("critical")) return "Critical";
        return "Medium";
    }

    private String findDependency(String s) {
        String lower = s.toLowerCase();
        if (lower.contains("depends on") || lower.contains("depending on")) {
            int idx = lower.indexOf("depends on");
            return s.substring(idx).trim();
        }
        if (lower.contains("after task")) {
            Pattern p = Pattern.compile("(after task\\s*#?\\d+)", Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(s);
            if (m.find()) return m.group();
        }
        return "";
    }

    private String findReason(String s) {
        String lower = s.toLowerCase();
        if (lower.contains("because") || lower.contains("since") || lower.contains("as ")) {
            Pattern p = Pattern.compile("(because|since|as)\\s+(.+)");
            Matcher m = p.matcher(s);
            if (m.find()) {
                return m.group(2);
            }
        }
        return "";
    }

    private String pickBestMemberForTask(Task t, TeamMember[] members) {
        // score by skill match: match skill words in description
        String desc = (t.getDescription() == null ? "" : t.getDescription().toLowerCase());
        TeamMember best = null; int bestScore = 0;
        for (TeamMember m : members) {
            int score = 0;
            if (m.getSkills() != null) {
                for (String sk : m.getSkills()) {
                    if (desc.contains(sk.toLowerCase())) score += 2;
                }
            }
            // match role keywords
            if (m.getRole()!=null && desc.contains(m.getRole().toLowerCase())) score += 2;
            // if name included in description, prefer
            if (desc.contains(m.getName().toLowerCase())) score += 5;
            if (score > bestScore) { bestScore = score; best = m; }
        }
        return best == null ? "" : best.getName();
    }
}
