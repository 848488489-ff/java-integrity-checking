package com.integritycheck;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Interactive Swing GUI (like a proper desktop tool, not a one-shot window).
 * A language selector (Auto / English / Chinese, default Auto which follows
 * the system locale), buttons to run the environment checks, the functional
 * self-tests, the speed benchmarks, or all of them, and a result pane. The
 * window stays open; closing it exits the program.
 */
public final class GuiApp {

    private GuiApp() {
    }

    public static void launch() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShow();
            }
        });
    }

    private static void createAndShow() {
        final JFrame f = new JFrame();
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        final JComboBox<String> lang = new JComboBox<String>(
                new String[]{"auto", "english", "chinese"});
        lang.setSelectedIndex(0);

        final JButton runEnv = new JButton();
        final JButton runSelf = new JButton();
        final JButton runAll = new JButton();

        final JTextArea ta = new JTextArea();
        ta.setEditable(false);
        ta.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));

        final JLabel langLabel = new JLabel();

        final Runnable refresh = new Runnable() {
            public void run() {
                Object sel = lang.getSelectedItem();
                if ("chinese".equals(sel)) {
                    Lang.setMode(Lang.Mode.CHINESE);
                } else if ("english".equals(sel)) {
                    Lang.setMode(Lang.Mode.ENGLISH);
                } else {
                    Lang.setMode(autoDetect());
                }
                f.setTitle(Lang.t("app.title"));
                langLabel.setText(Lang.t("gui.language"));
                runEnv.setText(Lang.t("gui.runEnv"));
                runSelf.setText(Lang.t("gui.runSelfTest"));
                runAll.setText(Lang.t("gui.runAll"));
            }
        };

        lang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                refresh.run();
            }
        });
        runAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                runAll(ta);
            }
        });
        runEnv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                runInBackground(ta, "env");
            }
        });
        runSelf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                runInBackground(ta, "selftest");
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.add(langLabel);
        top.add(lang);
        top.add(runEnv);
        top.add(runSelf);
        top.add(runAll);

        f.add(top, BorderLayout.NORTH);
        f.add(new JScrollPane(ta), BorderLayout.CENTER);
        f.setSize(780, 560);
        f.setLocationRelativeTo(null);
        refresh.run();
        f.setVisible(true);
        runAll(ta);
    }

    private static void runAll(final JTextArea ta) {
        runInBackground(ta, "all");
    }

    private static void runInBackground(final JTextArea ta, final String what) {
        new Thread(new Runnable() {
            public void run() {
                final java.util.List<Result> results = new java.util.ArrayList<Result>();
                if ("env".equals(what) || "all".equals(what)) {
                    results.addAll(EnvCheck.run());
                }
                if ("selftest".equals(what) || "all".equals(what)) {
                    results.addAll(SelfTest.run());
                }
                final StringBuilder sb = new StringBuilder();
                sb.append("===== ").append(Lang.t("gui.running")).append(' ')
                  .append(what).append(" =====\n");
                for (Result r : results) {
                    sb.append(renderLine(r)).append('\n');
                }
                sb.append('\n');
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        ta.append(sb.toString());
                        ta.setCaretPosition(ta.getDocument().getLength());
                    }
                });
            }
        }).start();
    }

    private static String renderLine(Result r) {
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(r.group).append("] ").append(r.name).append(": ")
          .append(r.statusText());
        if (!r.detail.isEmpty()) {
            sb.append(' ').append(r.detail);
        }
        if (r.ms > 0) {
            sb.append(" (").append(r.ms).append("ms)");
        }
        return sb.toString();
    }

    private static Lang.Mode autoDetect() {
        String l = Locale.getDefault().getLanguage();
        return "zh".equals(l) ? Lang.Mode.CHINESE : Lang.Mode.ENGLISH;
    }
}
