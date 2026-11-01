package sdams.model;

public interface Storable {
		/** @return the unique ID of this object */
	    String getId();
		/** @return this object as one pipe-seperated line, ready to write a file*/
	    String toFileString();
	
}
