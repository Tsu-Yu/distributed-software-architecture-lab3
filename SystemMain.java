

/**
 * @(#)SystemMain.java
 *
 * Copyright: Copyright (c) 2003,2004 Carnegie Mellon University
 *
 */

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Class to hold system main method.
 */
class SystemMain {

	/**
	 * Creates components and starts the system. Two parameters are expected, the name of the file
	 * containing the student data and the name of the file containing the course data.
	 *
	 * @param args array of input parameters
	 */
	public static void main(String args[]) {
		String studentFileName, courseFileName;
		// Check the number of parameters.
		if (args.length == 2) {
			studentFileName = args[0];
			courseFileName = args[1];
		} else {
			studentFileName = "bin/Students.txt";
			courseFileName = "bin/Courses.txt";		
		}

		// Check if input files exists.
		if (new File(studentFileName).exists() == false) {
			System.err.println("Could not find " + studentFileName);
			System.exit(1);
		}
		if (new File(courseFileName).exists() == false) {
			System.err.println("Could not find " + courseFileName);
			System.exit(1);
		}

		// Initialize event bus.
		EventBus.initialize();

		// Create components.
		try {
			Database db;
			db = new Database(studentFileName, courseFileName);

			ListAllStudentsHandler objCommandEventHandler1 =
				new ListAllStudentsHandler(
					db,
					EventBus.EV_LIST_ALL_STUDENTS,
					EventBus.EV_SHOW);
			ListAllCoursesHandler objCommandEventHandler2 =
				new ListAllCoursesHandler(
					db,
					EventBus.EV_LIST_ALL_COURSES,
					EventBus.EV_SHOW);
			ListStudentsRegisteredHandler objCommandEventHandler3 =
				new ListStudentsRegisteredHandler(
					db,
					EventBus.EV_LIST_STUDENTS_REGISTERED,
					EventBus.EV_SHOW);
			ListCoursesRegisteredHandler objCommandEventHandler4 =
				new ListCoursesRegisteredHandler(
					db,
					EventBus.EV_LIST_COURSES_REGISTERED,
					EventBus.EV_SHOW);
			ListCoursesCompletedHandler objCommandEventHandler5 =
				new ListCoursesCompletedHandler(
					db,
					EventBus.EV_LIST_COURSES_COMPLETED,
					EventBus.EV_SHOW);
			
			// [MODIFIED] (Modification C) Create conflict checker component
			CourseConflictChecker conflictChecker = new CourseConflictChecker(db);

			// [MODIFIED] (Modification A) Create logger component (logs everything shown to screen)
			OutputLogger logger = new OutputLogger("system.log");

			// [MODIFIED] (Modification B) Create overbook monitor component
			OverbookMonitor overbookMonitor = new OverbookMonitor(db);

			RegisterStudentHandler objCommandEventHandler6 =
				new RegisterStudentHandler(
					db,
					EventBus.EV_REGISTER_STUDENT,
					EventBus.EV_REGISTER_STUDENT_APPROVED
				);

			ClientInput objClientInput = new ClientInput();
			ClientOutput objClientOutput = new ClientOutput();

			// Start the system.
			objClientInput.start();
		} catch (FileNotFoundException e) {
			// Dump the exception information for debugging.
			e.printStackTrace();
			System.exit(1);
		} catch (IOException e) {
			// Dump the exception information for debugging.
			e.printStackTrace();
			System.exit(1);
		}
	}
}
