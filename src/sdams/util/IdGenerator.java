package sdams.util;

import java.util.List;

public final class IdGenerator {

	private IdGenerator() {}
	 public static String nextId(String prefix, List<String> existingIds) {
	        int max = 0;                                   // empty list -> first ID is 001
	        for (String id : existingIds) {
	            if (id != null && id.startsWith(prefix)) {
	                try {
	                    int number = Integer.parseInt(id.substring(prefix.length()));
	                    if (number > max) {
	                        max = number;
	                    }
	                } catch (NumberFormatException e) {
	                    // not a numeric ID for this prefix, ignore it
	                }
	            }
	        }
	        return String.format("%s%03d", prefix, max + 1);
	    }
	

}
