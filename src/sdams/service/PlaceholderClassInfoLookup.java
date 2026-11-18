package sdams.service;

import java.util.HashMap;
import java.util.Map;

public class PlaceholderClassInfoLookup implements ClassInfoLookup {

    private static class Info {
        String name, instructorId, discipline;
    }

    private final Map<String, Info> map = new HashMap<>();

    public void add(String classId, String name, String instructorId, String discipline) {
        Info i = new Info();
        i.name = name;
        i.instructorId = instructorId;
        i.discipline = discipline;
        map.put(classId, i);
    }

    @Override
    public String getClassName(String classId) {
        Info i = map.get(classId);
        return i == null ? classId : i.name;
    }

    @Override
    public String getInstructorId(String classId) {
        Info i = map.get(classId);
        return i == null ? "" : i.instructorId;
    }

    @Override
    public String getDiscipline(String classId) {
        Info i = map.get(classId);
        return i == null ? "" : i.discipline;
    }
}