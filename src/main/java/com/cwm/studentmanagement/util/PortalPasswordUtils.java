package com.cwm.studentmanagement.util;

/**
 * Helper for generating default student portal passwords by combining
 * the first 4 letters of the student's first name and their Serial No (ID).
 */
public final class PortalPasswordUtils {

	private PortalPasswordUtils() {
	}

	/**
	 * Extracts up to the first 4 letters of the student's first name.
	 */
	public static String extractFirstFourLetters(String firstName) {
		if (firstName == null) {
			return "";
		}
		String lettersOnly = firstName.replaceAll("[^A-Za-z]", "");
		String base = !lettersOnly.isEmpty() ? lettersOnly : firstName.trim().replaceAll("\\s+", "");
		return base.length() <= 4 ? base : base.substring(0, 4);
	}

	/**
	 * Generates the default student portal password as
	 * {@code <first 4 letters of firstName><serialNo>}.
	 */
	public static String generateDefaultPassword(String firstName, Long serialNo) {
		String prefix = extractFirstFourLetters(firstName);
		return serialNo != null ? prefix + serialNo : prefix;
	}
}
