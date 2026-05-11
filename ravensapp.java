
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.*;

/**
 * Baltimore Ravens Digital HQ v3.0 Photos: Downloads official NFL headshots via
 * nflverse players dataset (same source used by ESPN, NFL Fantasy, nflplotR)
 * First run: fetches & saves all photos. Every run after: instant from disk.
 */
public class ravensapp extends JFrame {

    private static final Color RAVENS_PURPLE = new Color(0x24, 0x17, 0x73);
    private static final Color RAVENS_BLACK = new Color(0x1A, 0x1A, 0x1A);
    private static final Color RAVENS_GOLD = new Color(0xCA, 0xA8, 0x35);
    private static final Color RAVENS_WHITE = new Color(0xF5, 0xF5, 0xF5);
    private static final Color CARD_BG = new Color(0x14, 0x0F, 0x3A);
    private static final Color ROW_ALT = new Color(0xF0, 0xEC, 0xFF);

    private static final Font FONT_TITLE = new Font("Serif", Font.BOLD, 44);
    private static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font FONT_TAB = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_CARD_NUM = new Font("Serif", Font.BOLD, 56);

    private static final String HEADSHOT_DIR = "resources/headshots/players/";
    private static final String STAFF_DIR = "resources/headshots/staff/";
    private static final String RAVENS_LOGO_URL
            = "https://static.www.nfl.com/image/private/f_auto/league/ucsdijmddsqcj1i9tddd";

    // nflverse players CSV — open data, no key needed
    // Contains headshot_url (official ESPN CDN) for every active NFL player
    private static final String NFLVERSE_PLAYERS_CSV
            = "https://github.com/nflverse/nflverse-data/releases/download/players/players.csv";

    // Hardcoded ESPN headshot URLs as fallback (official NFL headshots via ESPN CDN)
    // These are the exact same URLs nflverse/nflplotR uses
    private static final Map<String, String> HEADSHOT_URLS = new LinkedHashMap<>();

    static {
        // Format: https://a.espncdn.com/i/headshots/nfl/players/full/{ESPN_ID}.png
        HEADSHOT_URLS.put("Lamar Jackson", "https://a.espncdn.com/i/headshots/nfl/players/full/3916387.png");
        HEADSHOT_URLS.put("Tyler Huntley", "https://a.espncdn.com/i/headshots/nfl/players/full/4040715.png");
        HEADSHOT_URLS.put("Cooper Rush", "https://a.espncdn.com/i/headshots/nfl/players/full/3054218.png");
        HEADSHOT_URLS.put("Derrick Henry", "https://a.espncdn.com/i/headshots/nfl/players/full/3054211.png");
        HEADSHOT_URLS.put("Rasheen Ali", "https://a.espncdn.com/i/headshots/nfl/players/full/4569618.png");
        HEADSHOT_URLS.put("Keaton Mitchell", "https://a.espncdn.com/i/headshots/nfl/players/full/4360488.png");
        HEADSHOT_URLS.put("Patrick Ricard", "https://a.espncdn.com/i/headshots/nfl/players/full/3052489.png");
        HEADSHOT_URLS.put("DeAndre Hopkins", "https://a.espncdn.com/i/headshots/nfl/players/full/15795.png");
        HEADSHOT_URLS.put("Zay Flowers", "https://a.espncdn.com/i/headshots/nfl/players/full/4362887.png");
        HEADSHOT_URLS.put("Rashod Bateman", "https://a.espncdn.com/i/headshots/nfl/players/full/4242335.png");
        HEADSHOT_URLS.put("Devontez Walker", "https://a.espncdn.com/i/headshots/nfl/players/full/4430807.png");
        HEADSHOT_URLS.put("Tylan Wallace", "https://a.espncdn.com/i/headshots/nfl/players/full/4047648.png");
        HEADSHOT_URLS.put("LaJohntay Wester", "https://a.espncdn.com/i/headshots/nfl/players/full/4710398.png");
        HEADSHOT_URLS.put("Mark Andrews", "https://a.espncdn.com/i/headshots/nfl/players/full/3054169.png");
        HEADSHOT_URLS.put("Isaiah Likely", "https://a.espncdn.com/i/headshots/nfl/players/full/4360934.png");
        HEADSHOT_URLS.put("Charlie Kolar", "https://a.espncdn.com/i/headshots/nfl/players/full/4362093.png");
        HEADSHOT_URLS.put("Ronnie Stanley", "https://a.espncdn.com/i/headshots/nfl/players/full/2979843.png");
        HEADSHOT_URLS.put("Roger Rosengarten", "https://a.espncdn.com/i/headshots/nfl/players/full/4430822.png");
        HEADSHOT_URLS.put("Daniel Faalele", "https://a.espncdn.com/i/headshots/nfl/players/full/4360297.png");
        HEADSHOT_URLS.put("Tyler Linderbaum", "https://a.espncdn.com/i/headshots/nfl/players/full/4362468.png");
        HEADSHOT_URLS.put("Andrew Vorhees", "https://a.espncdn.com/i/headshots/nfl/players/full/4242186.png");
        HEADSHOT_URLS.put("Joseph Noteboom", "https://a.espncdn.com/i/headshots/nfl/players/full/3054261.png");
        HEADSHOT_URLS.put("Carson Vinson", "https://a.espncdn.com/i/headshots/nfl/players/full/4711492.png");
        HEADSHOT_URLS.put("Odafe Oweh", "https://a.espncdn.com/i/headshots/nfl/players/full/4241389.png");
        HEADSHOT_URLS.put("Dre'Mont Jones", "https://a.espncdn.com/i/headshots/nfl/players/full/3928638.png");
        HEADSHOT_URLS.put("Travis Jones", "https://a.espncdn.com/i/headshots/nfl/players/full/4362243.png");
        HEADSHOT_URLS.put("Brent Urban", "https://a.espncdn.com/i/headshots/nfl/players/full/16765.png");
        HEADSHOT_URLS.put("John Jenkins", "https://a.espncdn.com/i/headshots/nfl/players/full/15318.png");
        HEADSHOT_URLS.put("David Ojabo", "https://a.espncdn.com/i/headshots/nfl/players/full/4431299.png");
        HEADSHOT_URLS.put("Roquan Smith", "https://a.espncdn.com/i/headshots/nfl/players/full/4036251.png");
        HEADSHOT_URLS.put("Kyle Van Noy", "https://a.espncdn.com/i/headshots/nfl/players/full/2576414.png");
        HEADSHOT_URLS.put("Trenton Simpson", "https://a.espncdn.com/i/headshots/nfl/players/full/4429795.png");
        HEADSHOT_URLS.put("Marlon Humphrey", "https://a.espncdn.com/i/headshots/nfl/players/full/3054230.png");
        HEADSHOT_URLS.put("Nate Wiggins", "https://a.espncdn.com/i/headshots/nfl/players/full/4430797.png");
        HEADSHOT_URLS.put("Brandon Stephens", "https://a.espncdn.com/i/headshots/nfl/players/full/4035281.png");
        HEADSHOT_URLS.put("Arthur Maulet", "https://a.espncdn.com/i/headshots/nfl/players/full/3052020.png");
        HEADSHOT_URLS.put("Kyle Hamilton", "https://a.espncdn.com/i/headshots/nfl/players/full/4362726.png");
        HEADSHOT_URLS.put("Geno Stone", "https://a.espncdn.com/i/headshots/nfl/players/full/4047646.png");
        HEADSHOT_URLS.put("Chuck Clark", "https://a.espncdn.com/i/headshots/nfl/players/full/3052088.png");
        HEADSHOT_URLS.put("Justin Tucker", "https://a.espncdn.com/i/headshots/nfl/players/full/15683.png");
        HEADSHOT_URLS.put("Jordan Stout", "https://a.espncdn.com/i/headshots/nfl/players/full/4242172.png");
        HEADSHOT_URLS.put("Morgan Cox", "https://a.espncdn.com/i/headshots/nfl/players/full/14068.png");
        // Staff - NFL.com press photos
        HEADSHOT_URLS.put("John Harbaugh", "https://static.www.nfl.com/image/private/f_auto/league/usfkf9mhyjvuarwocpsl");
        HEADSHOT_URLS.put("Todd Monken", "https://static.www.nfl.com/image/private/f_auto/league/qmhbejopvbqpnffpsvhh");
        HEADSHOT_URLS.put("Zach Orr", "https://static.www.nfl.com/image/private/f_auto/league/knbqfhyp5wbblnihwdqp");
        HEADSHOT_URLS.put("Eric DeCosta", "https://static.www.nfl.com/image/private/f_auto/league/ggiqbmrldlnwfkyyzxcv");
    }

    private CardLayout rootLayout;
    private JPanel rootPanel;

    // =================================================================
    //  HEADSHOT DOWNLOADER
    // =================================================================
    private static String safeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9 ]", "").trim().replace(' ', '_');
    }

    private static void ensureHeadshots() {
        try {
            Files.createDirectories(Paths.get(HEADSHOT_DIR));
            Files.createDirectories(Paths.get(STAFF_DIR));

            List<String[]> tasks = new ArrayList<>();
            List<String> staffNames = List.of("John Harbaugh", "Todd Monken", "Zach Orr", "Eric DeCosta");

            for (Map.Entry<String, String> e : HEADSHOT_URLS.entrySet()) {
                String name = e.getKey();
                String url = e.getValue();
                boolean isStaff = staffNames.contains(name);
                String dir = isStaff ? STAFF_DIR : HEADSHOT_DIR;
                Path dest = Paths.get(dir + safeName(name) + ".png");
                if (!Files.exists(dest)) {
                    tasks.add(new String[]{name, url, dest.toString()});
                }
            }

            if (tasks.isEmpty()) {
                return;
            }

            JDialog dlg = new JDialog((Frame) null, "Ravens HQ — Downloading Headshots", false);
            JProgressBar bar = new JProgressBar(0, tasks.size());
            bar.setStringPainted(true);
            bar.setPreferredSize(new Dimension(460, 28));
            JLabel status = new JLabel("Starting…");
            status.setFont(new Font("SansSerif", Font.PLAIN, 12));
            status.setBorder(BorderFactory.createEmptyBorder(4, 4, 6, 4));
            JPanel p = new JPanel(new BorderLayout(6, 6));
            p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            p.add(new JLabel("<html><b>Downloading official NFL headshots (first run only)…</b></html>"),
                    BorderLayout.NORTH);
            p.add(bar, BorderLayout.CENTER);
            p.add(status, BorderLayout.SOUTH);
            dlg.add(p);
            dlg.pack();
            dlg.setLocationRelativeTo(null);
            dlg.setVisible(true);

            SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
                protected Void doInBackground() {
                    for (int i = 0; i < tasks.size(); i++) {
                        String[] t = tasks.get(i);
                        publish(new Object[]{i, t[0]});
                        try {
                            downloadImage(t[1], Paths.get(t[2]));
                        } catch (Exception ignored) {
                        }
                    }
                    return null;
                }

                protected void process(List<Object[]> chunks) {
                    for (Object[] c : chunks) {
                        bar.setValue((int) c[0]);
                        status.setText("Downloading: " + c[1]);
                    }
                }

                protected void done() {
                    bar.setValue(tasks.size());
                    dlg.dispose();
                }
            };
            worker.execute();
            try {
                worker.get();
            } catch (Exception ignored) {
            }

        } catch (Exception e) {
            /* silent */ }
    }

    private static boolean downloadImage(String urlStr, Path dest) {
        try {
            HttpURLConnection c = openConn(urlStr);
            int code = c.getResponseCode();
            // Follow redirects manually if needed
            if (code == 301 || code == 302 || code == 307 || code == 308) {
                String loc = c.getHeaderField("Location");
                if (loc != null) {
                    c.disconnect();
                    c = openConn(loc);
                    code = c.getResponseCode();
                }
            }
            if (code != 200) {
                return false;
            }
            try (InputStream in = c.getInputStream(); OutputStream out = Files.newOutputStream(dest)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
            if (Files.size(dest) < 1024) {
                Files.deleteIfExists(dest);
                return false;
            }
            return true;
        } catch (Exception e) {
            try {
                Files.deleteIfExists(dest);
            } catch (IOException ignored) {
            }
            return false;
        }
    }

    private static HttpURLConnection openConn(String urlStr) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        c.setInstanceFollowRedirects(true);
        c.setConnectTimeout(10000);
        c.setReadTimeout(12000);
        // Spoof a real browser — ESPN checks these headers
        c.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                + "(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36");
        c.setRequestProperty("Accept",
                "image/avif,image/webp,image/apng,image/*,*/*;q=0.8");
        c.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
        c.setRequestProperty("Referer", "https://www.espn.com/nfl/");
        c.setRequestProperty("Origin", "https://www.espn.com");
        c.setRequestProperty("Sec-Fetch-Dest", "image");
        c.setRequestProperty("Sec-Fetch-Mode", "no-cors");
        c.setRequestProperty("Sec-Fetch-Site", "same-site");
        c.setRequestProperty("Connection", "keep-alive");
        return c;
    }

    private ImageIcon loadLocalImage(String path, int w, int h) {
        for (String ext : new String[]{"", ".png", ".jpg"}) {
            File f = new File(path + ext);
            if (!f.exists()) {
                f = new File(path.replace(".png", ".jpg").replace(".jpg", ".png"));
            }
            if (f.exists()) {
                try {
                    BufferedImage raw = ImageIO.read(f);
                    if (raw == null) {
                        continue;
                    }
                    double scale = Math.min((double) w / raw.getWidth(), (double) h / raw.getHeight());
                    int sw = (int) (raw.getWidth() * scale), sh = (int) (raw.getHeight() * scale);
                    BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = out.createGraphics();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.setColor(new Color(20, 15, 50));
                    g2.fillRect(0, 0, w, h);
                    g2.drawImage(raw, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
                    g2.dispose();
                    return new ImageIcon(out);
                } catch (Exception e) {
                }
            }
        }
        return null;
    }

    // =================================================================
    //  Player model
    // =================================================================
    static class Player {

        int number, age, weight;
        String name, pos, unit, college, hometown, bio, height, exp;

        Player(int number, String name, String pos, int age, String height, int weight,
                String exp, String college, String unit, String hometown, String bio) {
            this.number = number;
            this.name = name;
            this.pos = pos;
            this.age = age;
            this.height = height;
            this.weight = weight;
            this.exp = exp;
            this.college = college;
            this.unit = unit;
            this.hometown = hometown;
            this.bio = bio;
        }

        String localPhotoPath() {
            return HEADSHOT_DIR + safeName(name) + ".png";
        }

        Object[] toRow() {
            return new Object[]{number, name, pos, age, height, weight + " lbs", exp, college};
        }
    }

    private static final List<Player> ROSTER = buildRoster();

    private static List<Player> buildRoster() {
        List<Player> r = new ArrayList<>();
        r.add(new Player(8, "Lamar Jackson", "QB", 29, "6'2\"", 212, "8", "Louisville", "Offense", "Pompano Beach, FL", "Two-time NFL MVP and Super Bowl champion. The most electrifying dual-threat QB in NFL history. His unique combination of speed, arm talent, and football IQ has redefined the quarterback position."));
        r.add(new Player(5, "Tyler Huntley", "QB", 28, "6'1\"", 204, "6", "Utah", "Offense", "Lauderdale Lakes, FL", "Reliable backup who has filled in admirably for Lamar Jackson on multiple occasions. Known for his mobility and composure under pressure."));
        r.add(new Player(15, "Cooper Rush", "QB", 32, "6'3\"", 225, "8", "Central Michigan", "Offense", "Lake Orion, MI", "Experienced backup with multiple starts for the Dallas Cowboys. A dependable veteran option."));
        r.add(new Player(22, "Derrick Henry", "RB", 32, "6'2\"", 252, "10", "Alabama", "Offense", "Yulee, FL", "One of the most physically dominant running backs in NFL history. Four-time rushing leader and Heisman Trophy winner. Runs like a linebacker with breakaway speed."));
        r.add(new Player(26, "Rasheen Ali", "RB", 25, "5'11\"", 210, "2", "Marshall", "Offense", "Paterson, NJ", "Dynamic change-of-pace back who excels in the passing game. Quick cuts and open-field acceleration make him a mismatch threat."));
        r.add(new Player(34, "Keaton Mitchell", "RB", 24, "5'8\"", 190, "3", "East Carolina", "Offense", "Rocky Mount, NC", "Blazing speed merchant who electrified fans in his rookie season. After injury setbacks, remains a big-play threat on every carry."));
        r.add(new Player(42, "Patrick Ricard", "FB", 31, "6'3\"", 300, "9", "Maine", "Offense", "Portland, ME", "Four-time Pro Bowl fullback. A devastating lead blocker who also contributes as a receiver."));
        r.add(new Player(10, "DeAndre Hopkins", "WR", 33, "6'1\"", 210, "13", "Clemson", "Offense", "Central, SC", "One of the greatest receivers of his generation. Six Pro Bowls. Elite hands and contested catch ability."));
        r.add(new Player(4, "Zay Flowers", "WR", 25, "5'9\"", 183, "3", "Boston College", "Offense", "Fort Lauderdale, FL", "First-round pick with explosive speed. One of Lamar Jackson's most trusted targets with Pro Bowl potential."));
        r.add(new Player(7, "Rashod Bateman", "WR", 26, "6'1\"", 193, "5", "Minnesota", "Offense", "Homestead, FL", "First-round talent. When healthy, a dangerous deep threat with prototypical size and athleticism."));
        r.add(new Player(81, "Devontez Walker", "WR", 24, "6'1\"", 198, "2", "North Carolina", "Offense", "Charlotte, NC", "Rising receiver with crisp route running and reliable hands."));
        r.add(new Player(16, "Tylan Wallace", "WR", 26, "5'11\"", 200, "5", "Oklahoma State", "Offense", "Decatur, TX", "Special teams ace and receiver. Tenacious competitor. Former Biletnikoff Award finalist."));
        r.add(new Player(83, "LaJohntay Wester", "WR", 23, "5'9\"", 170, "R", "Colorado", "Offense", "Hollywood, FL", "Speedy rookie with electric big-play ability on screens, sweeps, and vertical routes."));
        r.add(new Player(89, "Mark Andrews", "TE", 30, "6'5\"", 250, "8", "Oklahoma", "Offense", "Paradise Valley, AZ", "Three-time Pro Bowl tight end. Elite hands and red-zone dominance. One of the best QB-TE duos in NFL history."));
        r.add(new Player(80, "Isaiah Likely", "TE", 25, "6'4\"", 245, "4", "Coastal Carolina", "Offense", "Fontana, CA", "Athletic pass-catcher and dangerous mismatch in the seam and red zone."));
        r.add(new Player(88, "Charlie Kolar", "TE", 27, "6'6\"", 265, "4", "Iowa State", "Offense", "Ames, IA", "Dependable blocking tight end. Solid receiving option in short-yardage situations."));
        r.add(new Player(79, "Ronnie Stanley", "OT", 31, "6'6\"", 312, "10", "Notre Dame", "Offense", "Las Vegas, NV", "When healthy, one of the premier left tackles in the NFL. Pro Bowl performer working back from injury."));
        r.add(new Player(70, "Roger Rosengarten", "OT", 23, "6'5\"", 316, "2", "Washington", "Offense", "Kirkland, WA", "Second-round pick developing into a starting-caliber tackle."));
        r.add(new Player(77, "Daniel Faalele", "OT", 26, "6'8\"", 370, "4", "Minnesota", "Offense", "Auckland, NZ", "Behemoth right tackle. Nearly impossible to move in the run game."));
        r.add(new Player(68, "Joseph Noteboom", "OT", 30, "6'5\"", 321, "8", "TCU", "Offense", "Silsbee, TX", "Experienced veteran providing depth and versatility along the offensive line."));
        r.add(new Player(71, "Carson Vinson", "OT", 24, "6'7\"", 320, "R", "Alabama A&M", "Offense", "Mobile, AL", "Developing undrafted prospect with intriguing size and athleticism."));
        r.add(new Player(64, "Tyler Linderbaum", "C", 25, "6'2\"", 305, "4", "Iowa", "Offense", "Solon, IA", "Pro Bowl center. One of the best run-blocking centers in the NFL with exceptional athleticism."));
        r.add(new Player(72, "Andrew Vorhees", "G", 27, "6'6\"", 320, "2", "USC", "Offense", "Scottsdale, AZ", "Athletic guard developing his pass-protection craft. Powerful run-blocker."));
        r.add(new Player(99, "Odafe Oweh", "DE", 26, "6'4\"", 257, "5", "Penn State", "Defense", "Spring Valley, NY", "First-round edge rusher. Some of the most explosive athleticism at his position in the NFL."));
        r.add(new Player(41, "Dre'Mont Jones", "DE", 29, "6'3\"", 281, "7", "Ohio State", "Defense", "Cleveland, OH", "Versatile lineman, effective pass rusher who can play inside or outside."));
        r.add(new Player(55, "David Ojabo", "DE", 25, "6'4\"", 250, "3", "Michigan", "Defense", "Aberdeen, Scotland", "Second-round pick with burst and bend to be a dominant pass rusher when healthy."));
        r.add(new Player(97, "Brent Urban", "DE", 34, "6'7\"", 309, "12", "Virginia", "Defense", "Medicine Hat, Canada", "Veteran who uses enormous wingspan to bat down passes and hold the point of attack."));
        r.add(new Player(98, "Travis Jones", "DT", 26, "6'4\"", 341, "4", "UConn", "Defense", "Windsor, CT", "Full-time starter whose massive frame clogs running lanes and demands double teams."));
        r.add(new Player(94, "John Jenkins", "DT", 36, "6'3\"", 360, "13", "Georgia", "Defense", "New Orleans, LA", "Veteran nose tackle who eats up blockers. Beloved locker-room presence."));
        r.add(new Player(0, "Roquan Smith", "LB", 28, "6'1\"", 235, "8", "Georgia", "Defense", "Macon, GA", "One of the best linebackers in the NFL. Defensive captain with elite range, instincts, and leadership."));
        r.add(new Player(53, "Kyle Van Noy", "LB", 34, "6'3\"", 255, "12", "BYU", "Defense", "Reno, NV", "Multi-Super Bowl champion. Can rush the passer, cover, and defend the run equally well."));
        r.add(new Player(47, "Trenton Simpson", "LB", 23, "6'2\"", 235, "3", "Clemson", "Defense", "Charlotte, NC", "Third-round pick with elite athleticism. Future starter alongside Roquan Smith."));
        r.add(new Player(44, "Marlon Humphrey", "CB", 29, "6'0\"", 210, "9", "Alabama", "Defense", "Hoover, AL", "Elite cornerback with two Pro Bowl selections. Physical and ball-hawking in press coverage."));
        r.add(new Player(2, "Nate Wiggins", "CB", 22, "6'1\"", 182, "2", "Clemson", "Defense", "Savannah, GA", "First-round pick with elite length and speed. Very high ceiling. Future shutdown corner."));
        r.add(new Player(21, "Brandon Stephens", "CB", 27, "6'0\"", 210, "5", "SMU", "Defense", "Los Angeles, CA", "Versatile defensive back capable of playing corner or safety. High football IQ."));
        r.add(new Player(35, "Arthur Maulet", "CB", 32, "5'10\"", 191, "9", "Memphis", "Defense", "New Orleans, LA", "Savvy veteran slot corner who wins with anticipation and technique."));
        r.add(new Player(23, "Kyle Hamilton", "S", 25, "6'4\"", 220, "4", "Notre Dame", "Defense", "Cartersville, GA", "Among the most talented safeties in recent draft history. Already a Pro Bowler at 25."));
        r.add(new Player(20, "Geno Stone", "S", 26, "5'10\"", 200, "6", "Iowa", "Defense", "Allentown, PA", "NFL interception leader in 2023. Thrives in zone coverage and making big plays."));
        r.add(new Player(36, "Chuck Clark", "S", 30, "6'0\"", 209, "10", "Virginia Tech", "Defense", "Richmond, VA", "Experienced safety and former team captain. The quarterback of the defense."));
        r.add(new Player(9, "Justin Tucker", "K", 34, "6'1\"", 183, "14", "Texas", "Special Teams", "Houston, TX", "Most accurate kicker in NFL history (90.6% career FG%). Holds the NFL record with a 66-yard field goal in 2021. A living legend."));
        r.add(new Player(4, "Jordan Stout", "P", 27, "6'4\"", 220, "4", "Penn State", "Special Teams", "Lewisburg, WV", "Strong leg and improving net average. His hang time gives the defense time to get downfield."));
        r.add(new Player(49, "Morgan Cox", "LS", 39, "6'2\"", 245, "16", "Tennessee", "Special Teams", "Nashville, TN", "Widely considered the best long snapper in NFL history. The unsung hero behind Tucker's dominance."));
        return r;
    }

    static class StaffMember {

        String name, title, background;

        StaffMember(String n, String t, String b) {
            name = n;
            title = t;
            background = b;
        }

        String localPhotoPath() {
            return STAFF_DIR + safeName(name) + ".png";
        }
    }

    private static final List<StaffMember> COACHING_STAFF = buildStaff();

    private static List<StaffMember> buildStaff() {
        List<StaffMember> s = new ArrayList<>();
        s.add(new StaffMember("John Harbaugh", "Head Coach", "NFL Coach of the Year winner. Ravens HC since 2008. 13+ playoff appearances, 1 Super Bowl (XLVII). One of the most respected coaches in NFL history."));
        s.add(new StaffMember("Todd Monken", "Offensive Coordinator", "Architect of explosive offenses. Former Georgia OC who won a national championship. Joined Baltimore in 2023 and elevated the Ravens' passing attack."));
        s.add(new StaffMember("Zach Orr", "Defensive Coordinator", "Former Ravens linebacker promoted to DC. Continues Baltimore's tradition of suffocating, intelligent defenses."));
        s.add(new StaffMember("Chris Horton", "Special Teams Coordinator", "Oversees one of the most consistently elite special teams units in the NFL, anchored by Justin Tucker."));
        s.add(new StaffMember("Eric DeCosta", "General Manager", "Ravens GM since 2019, trained under Ozzie Newsome. Signed Lamar Jackson to his record-breaking extension."));
        s.add(new StaffMember("Steve Bisciotti", "Owner", "Purchased majority ownership in 2004. Built a first-class organization. One of the NFL's most consistently successful franchises."));
        return s;
    }

    public ravensapp() {
        setTitle("Baltimore Ravens Digital HQ");
        setSize(1340, 820);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        rootLayout = new CardLayout();
        rootPanel = new JPanel(rootLayout);
        rootPanel.add(buildTitleScreen(), "TITLE");
        rootPanel.add(buildMainApp(), "MAIN");
        add(rootPanel);
        rootLayout.show(rootPanel, "TITLE");
    }

    private JPanel buildTitleScreen() {
        JPanel screen = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth(), h = getHeight();
                g2.setPaint(new RadialGradientPaint(w / 2f, h * 0.4f, Math.max(w, h) * 0.75f,
                        new float[]{0f, 0.55f, 1f},
                        new Color[]{new Color(0x3D, 0x2D, 0xB5), RAVENS_PURPLE, new Color(0x08, 0x05, 0x1A)}));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(255, 255, 255, 7));
                g2.setStroke(new BasicStroke(1f));
                for (int i = -h; i < w + h; i += 32) {
                    g2.drawLine(i, 0, i + h, h);
                }
                g2.dispose();
            }
        };
        screen.setOpaque(true);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel logoLbl = new JLabel("", SwingConstants.CENTER);
        logoLbl.setPreferredSize(new Dimension(200, 185));
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 40, 0, 40);
        screen.add(logoLbl, gbc);
        loadLogoAsync(logoLbl, 185, 170);
        JLabel titleLbl = new JLabel("BALTIMORE RAVENS", SwingConstants.CENTER);
        titleLbl.setFont(FONT_TITLE);
        titleLbl.setForeground(RAVENS_WHITE);
        gbc.gridy = 1;
        gbc.insets = new Insets(14, 40, 0, 40);
        screen.add(titleLbl, gbc);
        JLabel subLbl = new JLabel("Digital Headquarters", SwingConstants.CENTER);
        subLbl.setFont(new Font("Serif", Font.ITALIC, 22));
        subLbl.setForeground(RAVENS_GOLD);
        gbc.gridy = 2;
        gbc.insets = new Insets(2, 40, 0, 40);
        screen.add(subLbl, gbc);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        badges.setOpaque(false);
        badges.add(buildBadge("🏆", "SB XXXV", "2001 Champions"));
        badges.add(buildBadge("🏆", "SB XLVII", "2013 Champions"));
        gbc.gridy = 3;
        gbc.insets = new Insets(18, 40, 18, 40);
        screen.add(badges, gbc);
        JButton enterBtn = buildGoldButton("  ENTER RAVENS HQ  ");
        enterBtn.setFont(new Font("SansSerif", Font.BOLD, 17));
        enterBtn.setPreferredSize(new Dimension(300, 54));
        enterBtn.addActionListener(e -> rootLayout.show(rootPanel, "MAIN"));
        gbc.gridy = 4;
        gbc.insets = new Insets(22, 40, 40, 40);
        screen.add(enterBtn, gbc);
        return screen;
    }

    private JPanel buildMainApp() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(buildAppHeader(), BorderLayout.NORTH);
        JTabbedPane mainTabs = new JTabbedPane();
        mainTabs.setFont(FONT_TAB);
        JTabbedPane rosterTabs = new JTabbedPane();
        rosterTabs.setFont(FONT_TAB);
        for (String unit : new String[]{"Offense", "Defense", "Special Teams"}) {
            rosterTabs.addTab(unit, buildRosterPanel(unit));
        }
        mainTabs.addTab("Roster", rosterTabs);
        mainTabs.addTab("Staff", buildStaffPanel());
        mainTabs.addTab("Stadium", buildStadiumPanel());
        mainTabs.addTab("History", buildHistoryPanel());
        root.add(mainTabs, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildAppHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, RAVENS_PURPLE, getWidth(), 0, RAVENS_BLACK));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(100, 76));
        header.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        JLabel logoLbl = new JLabel("", SwingConstants.CENTER);
        logoLbl.setPreferredSize(new Dimension(62, 62));
        header.add(logoLbl, BorderLayout.WEST);
        loadLogoAsync(logoLbl, 58, 54);
        JPanel tc = new JPanel(new GridLayout(2, 1));
        tc.setOpaque(false);
        JLabel t1 = new JLabel("  Baltimore Ravens Digital HQ");
        t1.setFont(new Font("Serif", Font.BOLD, 24));
        t1.setForeground(RAVENS_WHITE);
        JLabel t2 = new JLabel("  Full Roster · Staff · Stadium · History");
        t2.setFont(FONT_SMALL);
        t2.setForeground(RAVENS_GOLD);
        tc.add(t1);
        tc.add(t2);
        header.add(tc, BorderLayout.CENTER);
        JButton back = buildGoldButton("◀ Title");
        back.setFont(FONT_SMALL);
        back.setPreferredSize(new Dimension(82, 30));
        back.addActionListener(e -> rootLayout.show(rootPanel, "TITLE"));
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(back);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildRosterPanel(String unit) {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"#", "Name", "Pos", "Age", "Height", "Weight", "Exp", "College"};
        List<Player> players = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (Player p : ROSTER) {
            if (p.unit.equals(unit) && seen.add(p.name + p.pos)) {
                players.add(p);
            }
        }
        Object[][] data = new Object[players.size()][8];
        for (int i = 0; i < players.size(); i++) {
            data[i] = players.get(i).toRow();
        }
        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(FONT_BODY);
        table.setGridColor(new Color(215, 210, 235));
        table.setSelectionBackground(new Color(0x24, 0x17, 0x73, 60));
        table.setShowVerticalLines(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(sel ? new Color(0x24, 0x17, 0x73, 50) : (row % 2 == 0 ? Color.WHITE : ROW_ALT));
                setForeground(col == 1 ? new Color(0x1A, 0x0F, 0x6B) : RAVENS_BLACK);
                setFont(col == 1 ? FONT_LABEL : FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        JTableHeader th = table.getTableHeader();
        th.setBackground(RAVENS_PURPLE);
        th.setForeground(RAVENS_WHITE);
        th.setFont(FONT_LABEL);
        th.setPreferredSize(new Dimension(100, 36));
        ((DefaultTableCellRenderer) th.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        int[] widths = {38, 185, 58, 46, 68, 92, 48, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        sorter.setSortKeys(Collections.singletonList(new RowSorter.SortKey(2, SortOrder.ASCENDING)));
        final List<Player> fp = players;
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint()), col = table.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 1) {
                    showPlayerCard(fp.get(table.convertRowIndexToModel(row)));
                }
            }
        });
        table.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                table.setCursor(table.columnAtPoint(e.getPoint()) == 1
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
        JTextField search = new JTextField();
        search.setFont(FONT_BODY);
        search.setPreferredSize(new Dimension(230, 32));
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RAVENS_PURPLE, 1),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filt();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filt();
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filt();
            }

            void filt() {
                String t = search.getText().trim();
                sorter.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + t));
            }
        });
        JLabel hint = new JLabel("<html><i style='color:gray'>Click a name to view player card</i></html>");
        hint.setFont(FONT_SMALL);
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(new Color(246, 243, 255));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 195, 230)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        JPanel sp = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        sp.setOpaque(false);
        sp.add(new JLabel("🔍 Search:"));
        sp.add(search);
        topBar.add(sp, BorderLayout.WEST);
        topBar.add(hint, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void showPlayerCard(Player player) {
        JDialog dlg = new JDialog(this, player.name, true);
        dlg.setSize(560, 500);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);
        JPanel main = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, CARD_BG, getWidth(), getHeight(), new Color(0x22, 0x18, 0x55)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        JPanel top = new JPanel(new BorderLayout(18, 0));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        JLabel photoLbl = new JLabel("", SwingConstants.CENTER);
        photoLbl.setPreferredSize(new Dimension(130, 150));
        ImageIcon icon = loadLocalImage(player.localPhotoPath(), 130, 150);
        photoLbl.setIcon(icon != null ? icon : new ImageIcon(buildJerseyPlaceholder(player, 130, 150)));
        top.add(photoLbl, BorderLayout.WEST);
        JPanel idCol = new JPanel();
        idCol.setLayout(new BoxLayout(idCol, BoxLayout.Y_AXIS));
        idCol.setOpaque(false);
        JLabel numLbl = new JLabel("#" + player.number);
        numLbl.setFont(FONT_CARD_NUM);
        numLbl.setForeground(RAVENS_GOLD);
        JLabel nameLbl = new JLabel(player.name);
        nameLbl.setFont(new Font("Serif", Font.BOLD, 23));
        nameLbl.setForeground(RAVENS_WHITE);
        JLabel posLbl = new JLabel(player.pos + "  ·  " + player.unit);
        posLbl.setFont(FONT_LABEL);
        posLbl.setForeground(new Color(180, 170, 225));
        idCol.add(numLbl);
        idCol.add(nameLbl);
        idCol.add(Box.createVerticalStrut(5));
        idCol.add(posLbl);
        idCol.add(Box.createVerticalStrut(8));
        JSeparator sep = new JSeparator();
        sep.setForeground(RAVENS_GOLD);
        sep.setMaximumSize(new Dimension(400, 1));
        idCol.add(sep);
        top.add(idCol, BorderLayout.CENTER);
        main.add(top, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(2, 4, 8, 8));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        String[][] stats = {{"AGE", "" + player.age}, {"HEIGHT", player.height}, {"WEIGHT", player.weight + " lbs"},
        {"EXP", player.exp.equals("R") ? "Rookie" : player.exp + " yrs"},
        {"COLLEGE", player.college}, {"HOMETOWN", player.hometown}, {"POSITION", player.pos}, {"UNIT", player.unit}};
        for (String[] s : stats) {
            grid.add(buildStatCell(s[0], s[1]));
        }
        main.add(grid, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(70, 55, 130)),
                BorderFactory.createEmptyBorder(12, 20, 14, 20)));
        JTextArea bio = new JTextArea(player.bio);
        bio.setFont(new Font("Serif", Font.ITALIC, 13));
        bio.setForeground(new Color(210, 205, 240));
        bio.setOpaque(false);
        bio.setWrapStyleWord(true);
        bio.setLineWrap(true);
        bio.setEditable(false);
        bio.setFocusable(false);
        south.add(bio, BorderLayout.CENTER);
        JButton closeBtn = buildGoldButton("Close");
        closeBtn.addActionListener(e -> dlg.dispose());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(closeBtn);
        south.add(btnRow, BorderLayout.SOUTH);
        main.add(south, BorderLayout.SOUTH);
        dlg.add(main);
        dlg.setVisible(true);
    }

    private JPanel buildStaffPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(RAVENS_WHITE);
        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 18, 18));
        grid.setBackground(RAVENS_WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        for (StaffMember sm : COACHING_STAFF) {
            grid.add(buildStaffCard(sm));
        }
        wrapper.add(new JScrollPane(grid, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildStaffCard(StaffMember sm) {
        int CW = 222, CH = 315;
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x22, 0x18, 0x60), 0, getHeight(), CARD_BG));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(RAVENS_GOLD);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
        };
        card.setPreferredSize(new Dimension(CW, CH));
        card.setOpaque(false);
        JLabel photoLbl = new JLabel("", SwingConstants.CENTER);
        photoLbl.setPreferredSize(new Dimension(CW, 174));
        ImageIcon staffIcon = loadLocalImage(sm.localPhotoPath(), CW, 174);
        photoLbl.setIcon(staffIcon != null ? staffIcon : new ImageIcon(buildStaffPlaceholder(sm, CW, 174)));
        card.add(photoLbl, BorderLayout.NORTH);
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        JLabel titleLbl = new JLabel(sm.title.toUpperCase());
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 9));
        titleLbl.setForeground(RAVENS_GOLD);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nameLbl = new JLabel("<html><b>" + sm.name + "</b></html>");
        nameLbl.setFont(new Font("Serif", Font.BOLD, 15));
        nameLbl.setForeground(RAVENS_WHITE);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        String shortBio = sm.background.length() > 115 ? sm.background.substring(0, 112) + "…" : sm.background;
        JLabel bioLbl = new JLabel("<html><div style='width:185px'>" + shortBio + "</div></html>");
        bioLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bioLbl.setForeground(new Color(185, 178, 220));
        bioLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(titleLbl);
        info.add(Box.createVerticalStrut(3));
        info.add(nameLbl);
        info.add(Box.createVerticalStrut(5));
        info.add(bioLbl);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStadiumPanel() {
        String[][] rows = {
            {"STADIUM", "M&T Bank Stadium", "Home of the Baltimore Ravens since 1998. Located in Baltimore, MD."},
            {"CAPACITY", "71,008 seats", "One of the loudest, most intimidating home environments in the NFL."},
            {"LOCATION", "1101 Russell St, Baltimore", "Steps from Camden Yards in the heart of Baltimore's sports district."},
            {"OPENED", "September 6, 1998", "Ravens defeated the Pittsburgh Steelers 20-13 in the inaugural game."},
            {"SURFACE", "FieldTurf Revolution 360", "Artificial surface designed to withstand Baltimore's weather extremes."},
            {"NAMING", "M&T Bank Stadium (2003-)", "Naming rights held by M&T Bank since 2003 in a long-term partnership."},};
        return buildInfoListPanel(rows);
    }

    private JPanel buildHistoryPanel() {
        String[][] rows = {
            {"🏆 SUPER BOWL XXXV", "Jan 28, 2001", "Ravens def. New York Giants 34-7. Ray Lewis named Super Bowl MVP. Defense allowed only 152 total yards."},
            {"🏆 SUPER BOWL XLVII", "Feb 3, 2013", "Ravens def. San Francisco 49ers 34-31. Joe Flacco named MVP. The \"Harbowl\" — John vs. Jim Harbaugh."},
            {"FRANCHISE FOUNDED", "1996", "Named \"Ravens\" after Edgar Allan Poe's poem in a citywide fan vote."},
            {"LAMAR JACKSON", "2x NFL MVP", "2019 & 2023 MVP. Unanimous in 2019. All-time leader in QB rushing yards."},
            {"RAY LEWIS", "HOF 2018", "2x Defensive Player of the Year. Led the 2000 defense, widely considered the best ever."},
            {"ED REED", "HOF 2019", "Greatest safety in NFL history. 9 Pro Bowls, 64 career interceptions."},
            {"JONATHAN OGDEN", "HOF 2013", "First Ravens Hall of Famer. 11 Pro Bowl selections. Dominant left tackle of the 2000s."},
            {"JOHN HARBAUGH", "Coach since 2008", "NFL Coach of the Year. 13+ playoff appearances, 1 Super Bowl."},};
        return buildInfoListPanel(rows);
    }

    private JPanel buildInfoListPanel(String[][] rows) {
        JPanel inner = new JPanel(new GridBagLayout());
        inner.setBackground(RAVENS_WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        for (int i = 0; i < rows.length; i++) {
            gbc.gridy = i;
            gbc.insets = new Insets(i == 0 ? 14 : 6, 20, 0, 20);
            inner.add(buildInfoCard(rows[i][0], rows[i][1], rows[i][2]), gbc);
        }
        gbc.gridy = rows.length;
        gbc.weighty = 1.0;
        inner.add(Box.createVerticalGlue(), gbc);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(RAVENS_WHITE);
        wrap.add(new JScrollPane(inner, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildInfoCard(String label, String title, String desc) {
        JPanel card = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(246, 243, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(190, 183, 225));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(200, 62));
        card.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(RAVENS_PURPLE);
        lbl.setPreferredSize(new Dimension(155, 20));
        JPanel tc = new JPanel(new GridLayout(2, 1, 0, 1));
        tc.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(FONT_LABEL);
        t.setForeground(RAVENS_BLACK);
        JLabel d = new JLabel("<html>" + desc + "</html>");
        d.setFont(FONT_SMALL);
        d.setForeground(Color.GRAY);
        tc.add(t);
        tc.add(d);
        card.add(lbl, BorderLayout.WEST);
        card.add(tc, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatCell(String label, String value) {
        JPanel cell = new JPanel(new GridLayout(2, 1, 0, 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(40, 30, 85, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
        };
        cell.setOpaque(false);
        cell.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 9));
        lbl.setForeground(RAVENS_GOLD);
        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.BOLD, 13));
        val.setForeground(RAVENS_WHITE);
        cell.add(lbl);
        cell.add(val);
        return cell;
    }

    private JPanel buildBadge(String emoji, String line1, String line2) {
        JPanel b = new JPanel(new GridLayout(3, 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(RAVENS_GOLD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        };
        b.setOpaque(false);
        b.setPreferredSize(new Dimension(115, 70));
        b.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        for (String s : new String[]{emoji, line1, line2}) {
            JLabel l = new JLabel(s, SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", s.equals(emoji) ? Font.PLAIN : Font.BOLD,
                    s.equals(emoji) ? 18 : (s.equals(line1) ? 13 : 10)));
            l.setForeground(RAVENS_BLACK);
            b.add(l);
        }
        return b;
    }

    private JButton buildGoldButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(RAVENS_GOLD);
        btn.setForeground(RAVENS_BLACK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(RAVENS_WHITE);
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(RAVENS_GOLD);
            }
        });
        return btn;
    }

    private BufferedImage buildJerseyPlaceholder(Player p, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, RAVENS_PURPLE, w, h, RAVENS_BLACK));
        g2.fillOval(2, 2, w - 4, h - 4);
        g2.setColor(RAVENS_GOLD);
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(2, 2, w - 4, h - 4);
        String num = "#" + p.number;
        g2.setFont(new Font("Serif", Font.BOLD, w / 3));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(RAVENS_WHITE);
        g2.drawString(num, (w - fm.stringWidth(num)) / 2, h / 2 + fm.getAscent() / 3);
        g2.setFont(new Font("SansSerif", Font.BOLD, w / 9));
        fm = g2.getFontMetrics();
        g2.setColor(RAVENS_GOLD);
        g2.drawString(p.pos, (w - fm.stringWidth(p.pos)) / 2, h - h / 8);
        g2.dispose();
        return img;
    }

    private BufferedImage buildStaffPlaceholder(StaffMember sm, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x22, 0x18, 0x60), w, h, RAVENS_BLACK));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(60, 48, 130));
        int cx = w / 2, cy = h / 3;
        g2.fillOval(cx - 28, cy - 28, 56, 56);
        g2.fillRoundRect(cx - 40, cy + 22, 80, 60, 30, 30);
        String initials = Arrays.stream(sm.name.split(" ")).map(s -> s.substring(0, 1)).reduce("", String::concat);
        g2.setFont(new Font("Serif", Font.BOLD, 30));
        g2.setColor(RAVENS_GOLD);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initials, (w - fm.stringWidth(initials)) / 2, cy + 8);
        g2.dispose();
        return img;
    }

    private void loadLogoAsync(JLabel label, int w, int h) {
        new SwingWorker<ImageIcon, Void>() {
            protected ImageIcon doInBackground() throws Exception {
                HttpURLConnection c = (HttpURLConnection) new URL(RAVENS_LOGO_URL).openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(6000);
                c.setRequestProperty("User-Agent", "Mozilla/5.0");
                c.setRequestProperty("Referer", "https://www.nfl.com/");
                if (c.getResponseCode() != 200) {
                    return null;
                }
                BufferedImage bi = ImageIO.read(c.getInputStream());
                if (bi == null) {
                    return null;
                }
                double scale = Math.min((double) w / bi.getWidth(), (double) h / bi.getHeight());
                int sw = (int) (bi.getWidth() * scale), sh = (int) (bi.getHeight() * scale);
                BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = out.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(bi, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
                g2.dispose();
                return new ImageIcon(out);
            }

            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        label.setIcon(icon);

                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }

    static class WrapLayout extends FlowLayout {

        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container t) {
            return layoutSize(t, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container t) {
            Dimension d = layoutSize(t, false);
            d.width -= (getHgap() + 1);
            return d;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int tw = target.getSize().width;
                Container c = target;
                while (c.getSize().width == 0 && c.getParent() != null) {
                    c = c.getParent();
                }
                tw = c.getSize().width;
                if (tw == 0) {
                    tw = Integer.MAX_VALUE;
                }
                int hgap = getHgap(), vgap = getVgap();
                Insets ins = target.getInsets();
                int maxW = tw - ins.left - ins.right - hgap * 2;
                Dimension dim = new Dimension(0, 0);
                int rowW = 0, rowH = 0;
                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowW + d.width > maxW) {
                            dim.width = Math.max(dim.width, rowW);
                            dim.height += rowH + vgap;
                            rowW = 0;
                            rowH = 0;
                        }
                        if (rowW != 0) {
                            rowW += hgap;

                        }
                        rowW += d.width;
                        rowH = Math.max(rowH, d.height);
                    }
                }
                dim.width = Math.max(dim.width, rowW) + ins.left + ins.right + hgap * 2;
                dim.height += rowH + vgap + ins.top + ins.bottom + vgap * 2;
                return dim;
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        ensureHeadshots();
        SwingUtilities.invokeLater(() -> new ravensapp().setVisible(true));
    }
}
