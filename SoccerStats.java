import java.io.*;
import java.util.*;
import java.util.Map.Entry;

/*
    Date created: November 28, 2023
    Course: CSCI 2073
    Program Description: SoccerStats shows soccer game statistics from home and away team
    Name: Jairius Burks
 */

/**
 * SoccerStats is used to keep track of the teams followed by wins, losses, and
 * draws
 * SoccerStats is used to keep track of the teams followed by points, goals
 * scored, and goals against
 */

public class SoccerStats {

    /**
     * Stats class uses instance variables to update game information
     */
    protected class Stats {
        
         //The name of the teams
        public String teamName;
        
         // The number of points they will earn
        public int points = 0;

         // the number of wins of both teams
        public int wins = 0;

         // the number of loses of both teams
        public int losses = 0;

         // the number of goals scored for both teams
        public int goalsScored = 0;

		// the number of goals against for both teams
        public int goalsAgainst = 0;

         // the number of draws that both teams have
        public int draws = 0;

        /**
         * This method updates the game scores
         * if the home team score is greater than the away team score, they will earn a
         * win and 3 points
         * if the home team score is less than the away team score, they will earn a
         * loss
         * if both team scores are equal, they will both earn a draw and one point
         * 
         * @param thisScore  score of the home team
         * @param otherScore score of the away team
         */
        public void updateStats(int thisScore, int otherScore) {
            if (thisScore > otherScore) {
                wins++;
                points += 3;
            }

            else if (thisScore < otherScore)
                losses++;

            else if (thisScore == otherScore) {
                draws++;
                points++;

            }

            goalsScored += thisScore;
            goalsAgainst += otherScore;

        }
    }

    /**
     * a map that is used to store game information such as teams, scores, # of
     * points
     * It's also used to store # of wins and losses
     */
    private Map<String, Stats> aMap = new HashMap<>();

    /**
     * SoccerStats constructor reads from a file and stores the information in a Map
     * 
     * @param csvFile file that shows soccer statistics
     */
    public SoccerStats(String csvFile) {
        try {
            Scanner scan = new Scanner(new File(csvFile));
            while (scan.hasNextLine()) {
                String fullLines = scan.nextLine();
                String[] str = fullLines.split(",");
                String home = str[0];
                String away = str[1];
                int homeScore = Integer.parseInt(str[2]);
                int awayScore = Integer.parseInt(str[3]);

                if (aMap.containsKey(home)) {
                    Stats s = aMap.get(home);
                    s.updateStats(homeScore, awayScore);
                }

                else {
                    Stats statistics = new Stats();
                    aMap.put(home, statistics);
                    statistics.updateStats(homeScore, awayScore);
                    statistics.teamName = home;
                }

                if (aMap.containsKey(away)) {
                    Stats stats = aMap.get(away);
                    stats.updateStats(awayScore, homeScore);
                }

                else {
                    Stats s1 = new Stats();
                    aMap.put(away, s1);
                    s1.updateStats(awayScore, homeScore);
                    s1.teamName = away;
                }

            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found exception");
        }

    }

    /**
     * 
     * @param statsFile method to process a file containing a number of requests for
     *                  league statistics.
     *                  a Scanner is declared to read lines from a file
     *                  uses conditional statements to check whether the next input
     *                  is equal to any of the three methods
     * @return the temp variable
     */
    public String getStats(String statsFile) {
        String temp = "";
        try {
            Scanner keyboard = new Scanner(new File(statsFile));

            while (keyboard.hasNextLine()) {
                String lines = keyboard.nextLine();
                Scanner input = new Scanner(lines);
                String nextInput = input.next();

                if (nextInput.equals("STATS")) {
                    String teamName = input.nextLine();
                    teamName = teamName.substring(1);
                    temp += STATS(teamName) + "\n";
                }

                else if (nextInput.equals("BEST")) {
                    temp += BEST() + "\n";
                }

                else if (nextInput.equals("HSCORING")) {
                    temp += HSCORING() + "\n";
                }

            }

        }

        catch (FileNotFoundException e) {
            System.out.println("We could not find the file");
        }

        return temp;
    }

    /**
     * displays the team name, wins, draws, losses, goals for, goals against, and
     * points
     * returns NOT FOUND if the team does not exist
     * 
     * @param name name of the teams
     * @return the game information
     */
    public String STATS(String name) {

        Stats s2 = aMap.get(name);
        if (s2 == null) {
            return "TEAM: " + name + " NOT FOUND";
        }
        return "TEAM: " + s2.teamName + " W: " + s2.wins + " D: " + s2.draws + " L: " + s2.losses + " GF: "
                + s2.goalsScored + " GA: " + s2.goalsAgainst + " PTS: " + s2.points;
    }

    /**
     * displays the best team with the largest number of points.
     * 
     * @return the best team with the largest amount of points
     */
    public String BEST() {
        Stats bestTeam = getBestTeam();
        return "BEST: " + bestTeam.teamName + " W: " + bestTeam.wins + " D: " + bestTeam.draws + " L: "
                + bestTeam.losses + " GF: "
                + bestTeam.goalsScored + " GA: " + bestTeam.goalsAgainst + " PTS: " + bestTeam.points;
    }

    /**
     * display the names of any teams that have scored more goals than the BEST team
     * 
     * @return the names of any teams that have scored more goals than the BEST team
     *         if the team does not exist, then it returns "NONE"
     */
    public String HSCORING() {
        boolean found = false;
        String total = "";
        Stats bestTeam = getBestTeam();
        for (Entry<String, Stats> s : aMap.entrySet()) {
            Stats stats = s.getValue();
            if (bestTeam.goalsScored < stats.goalsScored) {

                if (found == false) {
                    total += stats.teamName;
                    found = true;
                }

                else {
                    total += ", " + stats.teamName;
                }
            }

        }

        if (total.equals(""))
            return "HIGH SCORERS: NONE";

        return "HIGH SCORERS: " + total;
    }

    /**
     * this method uses a for each loop to check if largest is empty
     * this method initializes a stats object
     * if largest is empty, set largest equal to stats
     * 
     * @return the largest number of points
     */
    private Stats getBestTeam() {

        Stats largest = null;
        for (Entry<String, Stats> s : aMap.entrySet()) {
            Stats stats = s.getValue();
            if (largest == null)
                largest = stats;

            if (largest.points < stats.points)
                largest = stats;

            else if (largest.points == stats.points) {
                int largestGoalDiff = largest.goalsScored - largest.goalsAgainst;
                int statsDiff = stats.goalsScored - stats.goalsAgainst;

                if (largestGoalDiff < statsDiff)
                    largest = stats;

                else if (largestGoalDiff == statsDiff) {
                    if (largest.goalsScored < stats.goalsScored)
                        largest = stats;
                }

            }

        }
        return largest;

    }

}
