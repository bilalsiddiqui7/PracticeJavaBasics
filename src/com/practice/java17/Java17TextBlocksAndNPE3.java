package com.practice.java17;


public class Java17TextBlocksAndNPE3 {

    public static void main(String[] args) {

        // ==================================================
        // 1. TEXT BLOCKS IN JAVA
        // ==================================================

        /*
         * Text Blocks were introduced in Java 13 (Preview).
         * They became a permanent feature in Java 15.
         *
         * Syntax: Triple double quotes (""")
         *
         * Used to write multi-line strings easily.
         * Common use cases: JSON, SQL, HTML, XML.
         */

        System.out.println("========== TEXT BLOCKS ==========");

        // BEFORE TEXT BLOCKS:
        // We had to use concatenation and \n.

        String oldJson = "{\n" +
                "  \"id\": 101,\n" +
                "  \"name\": \"Rahul\"\n" +
                "}";

        System.out.println("Old way:");
        System.out.println(oldJson);


        // AFTER TEXT BLOCKS:
        // No need for multiple concatenations.
        // No need to escape normal double quotes.

        String json = """
                {
                  "id": 101,
                  "name": "Rahul",
                  "city": "Pune"
                }
                """;

        System.out.println("\nUsing Text Blocks:");
        System.out.println(json);


        // TEXT BLOCK WITH SQL QUERY

        String sql = """
                SELECT id, name, salary
                FROM employee
                WHERE salary > 30000
                """;

        System.out.println("SQL Query:");
        System.out.println(sql);


        // TEXT BLOCK WITH HTML

        String html = """
                <html>
                    <body>
                        <h1>Hello Java 17</h1>
                        <p>Learning Text Blocks</p>
                    </body>
                </html>
                """;

        System.out.println("HTML:");
        System.out.println(html);


        // ==================================================
        // 2. HELPFUL NULL POINTER EXCEPTION
        // ==================================================

        /*
         * Helpful NullPointerExceptions were introduced
         * in Java 14.
         *
         * Available in Java 17 and enabled by default.
         *
         * Earlier:
         * NullPointerException messages were often unclear.
         *
         * Now:
         * Java tells us which reference was null.
         */

        System.out.println("\n========== NULL POINTER EXCEPTION ==========");

        // Example 1: Simple NullPointerException

        String name = null;

        try {

            // name is null, so length() cannot be called.
            System.out.println(name.length());

        } catch (NullPointerException e) {

            // Java 17 gives a more helpful exception message.
            System.out.println("Exception Message:");
            System.out.println(e.getMessage());
        }


        // Example 2: NullPointerException with objects

        Alien alien = new Alien();

        try {

            // alien is not null.
            // But alien.address is null.
            // Accessing city through address causes NPE.

            System.out.println(alien.address.city);

        } catch (NullPointerException e) {

            System.out.println("\nNested Object Exception:");
            System.out.println(e.getMessage());
        }


        // ==================================================
        // 3. HOW TO ENABLE / DISABLE HELPFUL NPE
        // ==================================================

        /*
         * Java 17 enables helpful NPE messages by default.
         *
         * Enable:
         * -XX:+ShowCodeDetailsInExceptionMessages
         *
         * Disable:
         * -XX:-ShowCodeDetailsInExceptionMessages
         *
         * These are JVM options, not Java statements.
         */

        System.out.println("\n========== JAVA 17 REVISION ==========");

        System.out.println("Text Blocks: Permanent from Java 15");
        System.out.println("Helpful NPE: Introduced in Java 14");
        System.out.println("Helpful NPE: Enabled by default in Java 17");

    }
}


// Employee class
class Alien {

    Address address;
}


// Address class
class Address {

    String city;
}
