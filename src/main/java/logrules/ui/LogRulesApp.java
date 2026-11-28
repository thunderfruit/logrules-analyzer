package logrules.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import java_cup.runtime.Symbol;
import logrules.ast.Diagnostic;
import logrules.ast.Rule;
import logrules.engine.Engine;
import logrules.engine.Match;
import logrules.lexer.RulesLexer;
import logrules.log.HttpEvent;
import logrules.log.LogReadResult;
import logrules.log.LogReader;
import logrules.parser.RuleParser;
import logrules.parser.SymbolNames;
import logrules.report.Report;
import logrules.report.RunSummary;
import logrules.semantic.SemanticChecker;

/** Desktop window over the LogRules pipeline: open rules and a log, analyze, see the matches line by line. */
public final class LogRulesApp {
    private static final Color BG = new Color(0xE6ECF1);
    private static final Color PANEL = Color.WHITE;
    private static final Color INK = new Color(0x14202B);
    private static final Color MUTED = new Color(0x5B6A78);
    private static final Color LINE = new Color(0xD2DBE3);
    private static final Color HIT = new Color(0x0D7A73);
    private static final Color HIT_BG = new Color(0xD4EEEB);
    private static final Color CLEAN = new Color(0x3D6FB6);
    private static final Color WARN = new Color(0xB26A00);
    private static final Color WARN_BG = new Color(0xFBE8C4);
    private static final Color ERR = new Color(0xB3261E);
    private static final Color EMPTY = new Color(0xAAB6C1);
    private static final Font SANS = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    private static final Font BOLD = SANS.deriveFont(Font.BOLD);
    private static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 14);

    /** How a log line was classified, with the rules that matched it. */
    private record LogLine(int number, String text, String kind, List<String> ruleIds) {
    }

    private final JFrame frame = new JFrame("LogRules");
    private final JTextArea rulesArea = new JTextArea();
    private final JLabel rulesState = new JLabel(" ");
    private final JLabel rulesFile = new JLabel("sin archivo");
    private final JLabel logFile = new JLabel("sin archivo");
    private final DefaultListModel<LogLine> logModel = new DefaultListModel<>();
    private final JPanel results = new JPanel();
    private final JPanel tiles = new JPanel(new GridLayout(1, 4, 20, 0));
    private final JPanel cards = new JPanel(new GridLayout(1, 0, 20, 0));
    private final JLabel filterNote = new JLabel(" ");
    private final JTextArea detail = new JTextArea();
    private String logText = "";
    private List<Rule> rules = List.of();
    private LogReadResult logResult;
    private List<Match> matches = List.of();
    private String selectedRule;
    private String selectedStage = "lex";
    private Bar bar;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LogRulesApp().show());
    }

    private void show() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(28, 28, 28, 28));

        root.add(title());
        root.add(Box.createVerticalStrut(24));
        root.add(steps());
        root.add(Box.createVerticalStrut(32));
        root.add(editors());
        root.add(Box.createVerticalStrut(32));
        root.add(resultsSection());
        root.add(Box.createVerticalStrut(32));
        root.add(pipelineSection());

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(scroll);
        frame.setSize(1280, 860);
        frame.setLocationRelativeTo(null);

        loadIfExists("data/samples/example.rules", true);
        loadIfExists("data/samples/access.log", false);
        frame.setVisible(true);
    }

    // ---- sections ----

    private Block title() {
        JPanel p = row();
        JLabel t = new JLabel("LogRules");
        t.setFont(SANS.deriveFont(Font.BOLD, 30f));
        t.setForeground(INK);
        JLabel s = new JLabel("   Busca en un log de accesos HTTP las líneas que cumplen sus reglas.");
        s.setFont(SANS);
        s.setForeground(MUTED);
        p.add(t);
        p.add(s);
        return new Block(p);
    }

    private Block steps() {
        JPanel p = new JPanel(new GridLayout(1, 3, 20, 0));
        p.setOpaque(false);
        p.add(stepButton("1", "Abrir las reglas", rulesFile, false, e -> openFile(true)));
        p.add(stepButton("2", "Abrir el log", logFile, false, e -> openFile(false)));
        p.add(stepButton("3", "Analizar", new JLabel("Buscar las coincidencias"), true, e -> analyze()));
        return new Block(p, 90);
    }

    private JButton stepButton(String n, String label, JLabel sub, boolean primary, java.awt.event.ActionListener a) {
        JButton b = new JButton("<html><span style='font-size:15px'><b>" + n + "&nbsp;&nbsp;" + label + "</b></span></html>");
        b.setLayout(new BorderLayout());
        sub.setFont(SANS.deriveFont(13f));
        sub.setBorder(new EmptyBorder(0, 0, 0, 0));
        b.setFont(BOLD);
        b.setFocusPainted(false);
        b.setBackground(primary ? INK : PANEL);
        b.setForeground(primary ? Color.WHITE : INK);
        sub.setForeground(primary ? new Color(0xCBD5DD) : MUTED);
        b.setBorder(new javax.swing.border.CompoundBorder(new LineBorder(primary ? INK : LINE, 2, true), new EmptyBorder(14, 22, 14, 22)));
        b.setHorizontalAlignment(JButton.LEFT);
        b.add(sub, BorderLayout.SOUTH);
        b.addActionListener(a);
        return b;
    }

    private Block editors() {
        JPanel p = new JPanel(new GridLayout(1, 2, 28, 0));
        p.setOpaque(false);

        rulesArea.setFont(MONO);
        rulesArea.setMargin(new java.awt.Insets(10, 12, 10, 12));
        JPanel left = box("Reglas", rulesState, new JScrollPane(rulesArea));

        JList<LogLine> list = new JList<>(logModel);
        list.setCellRenderer((l, v, i, sel, foc) -> renderLine(v));
        list.setFixedCellHeight(30);
        JPanel right = box("Log", null, new JScrollPane(list));

        p.add(left);
        p.add(right);
        return new Block(p, 340);
    }

    private JPanel box(String name, JLabel state, Component body) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(new LineBorder(LINE, 1, true));
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(PANEL);
        head.setBorder(new EmptyBorder(12, 18, 12, 18));
        JLabel n = new JLabel(name);
        n.setFont(BOLD);
        head.add(n, BorderLayout.WEST);
        if (state != null) {
            state.setFont(BOLD);
            head.add(state, BorderLayout.EAST);
        }
        p.add(head, BorderLayout.NORTH);
        if (body instanceof JScrollPane sp) {
            sp.setBorder(new MatteBorder(1, 0, 0, 0, LINE));
        }
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private Block resultsSection() {
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setOpaque(false);
        tiles.setOpaque(false);
        cards.setOpaque(false);
        bar = new Bar();
        results.add(heading("Resultado", "Pulse Analizar para ver cuántas líneas cumplen cada regla."));
        results.add(Box.createVerticalStrut(16));
        results.add(fixed(tiles, 100));
        results.add(Box.createVerticalStrut(20));
        results.add(fixed(bar, 28));
        results.add(Box.createVerticalStrut(24));
        results.add(fixed(cards, 110));
        filterNote.setFont(SANS);
        filterNote.setForeground(MUTED);
        results.add(Box.createVerticalStrut(10));
        results.add(filterNote);
        return new Block(results);
    }

    private Block pipelineSection() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.add(heading("Cómo lo hizo", "El recorrido de la regla elegida (o de la primera) dentro del programa."));
        p.add(Box.createVerticalStrut(16));

        JPanel flow = new JPanel(new GridLayout(1, 5, 14, 0));
        flow.setOpaque(false);
        ButtonGroup g = new ButtonGroup();
        String[][] nodes = {
            {"lex", "Lexer", "texto a tokens"}, {"par", "Parser", "tokens a árbol"}, {"sem", "Semántico", "campos y tipos"},
            {"eng", "Motor", "regla contra línea"}, {"rep", "Reporte", "coincidencias y totales"}};
        for (String[] n : nodes) {
            JToggleButton b = new JToggleButton("<html><b>" + n[1] + "</b><br><span style='font-size:11px'>" + n[2] + "</span></html>", n[0].equals(selectedStage));
            b.setFont(SANS);
            b.setFocusPainted(false);
            b.setHorizontalAlignment(JToggleButton.LEFT);
            b.setBorder(new javax.swing.border.CompoundBorder(new LineBorder(LINE, 2, true), new EmptyBorder(12, 16, 12, 16)));
            b.addActionListener(e -> {
                selectedStage = n[0];
                refreshDetail();
            });
            g.add(b);
            flow.add(b);
        }
        p.add(fixed(flow, 70));
        p.add(Box.createVerticalStrut(16));
        detail.setEditable(false);
        detail.setFont(MONO);
        detail.setMargin(new java.awt.Insets(14, 18, 14, 18));
        JScrollPane sp = new JScrollPane(detail);
        sp.setBorder(new LineBorder(LINE, 1, true));
        sp.setPreferredSize(new Dimension(100, 220));
        p.add(fixed(sp, 220));
        return new Block(p);
    }

    private JPanel heading(String title, String hint) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(SANS.deriveFont(Font.BOLD, 22f));
        JLabel h = new JLabel(hint);
        h.setFont(SANS);
        h.setForeground(MUTED);
        p.add(t);
        p.add(h);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return p;
    }

    // ---- actions ----

    private void openFile(boolean isRules) {
        JFileChooser fc = new JFileChooser(Path.of("data/samples").toFile().exists() ? "data/samples" : ".");
        if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            load(fc.getSelectedFile().toPath(), isRules);
        }
    }

    private void loadIfExists(String path, boolean isRules) {
        Path p = Path.of(path);
        if (Files.exists(p)) {
            load(p, isRules);
        }
    }

    private void load(Path p, boolean isRules) {
        try {
            String text = Files.readString(p);
            if (isRules) {
                rulesArea.setText(text);
                rulesFile.setText(p.getFileName().toString());
            } else {
                logText = text;
                logFile.setText(p.getFileName().toString());
                showRawLog();
            }
        } catch (IOException e) {
            rulesState.setForeground(ERR);
            rulesState.setText("No se pudo leer " + p.getFileName());
        }
    }

    private void showRawLog() {
        logModel.clear();
        String[] lines = logText.split("\r?\n", -1);
        int count = lines.length - (logText.endsWith("\n") ? 1 : 0);
        for (int i = 0; i < count; i++) {
            logModel.addElement(new LogLine(i + 1, lines[i], lines[i].isBlank() ? "empty" : "raw", List.of()));
        }
    }

    private void analyze() {
        selectedRule = null;
        RuleParser.Result parsed = RuleParser.parse(rulesArea.getText());
        List<Diagnostic> errors = parsed.ok() ? SemanticChecker.check(parsed.ast()) : parsed.errors();
        if (!errors.isEmpty()) {
            Diagnostic d = errors.get(0);
            rulesState.setForeground(ERR);
            rulesState.setText("Error en la línea " + d.line() + ", columna " + d.column() + ": " + d.message());
            rules = List.of();
            matches = List.of();
            logResult = null;
            showRawLog();
            refreshResults();
            return;
        }
        rules = parsed.ast().rules();
        rulesState.setForeground(HIT);
        rulesState.setText(rules.size() + (rules.size() == 1 ? " regla válida" : " reglas válidas"));
        logResult = LogReader.read(logText);
        matches = Engine.evaluate(rules, logResult.events());
        classifyLog();
        refreshResults();
    }

    private void classifyLog() {
        Map<Integer, List<String>> byLine = new HashMap<>();
        matches.forEach(m -> byLine.computeIfAbsent(m.line(), k -> new ArrayList<>()).add(m.ruleId()));
        Set<Integer> bad = logResult.malformed().stream().map(Diagnostic::line).collect(Collectors.toSet());
        logModel.clear();
        String[] lines = logText.split("\r?\n", -1);
        int count = lines.length - (logText.endsWith("\n") ? 1 : 0);
        for (int i = 0; i < count; i++) {
            int n = i + 1;
            String kind = lines[i].isBlank() ? "empty" : bad.contains(n) ? "mal" : byLine.containsKey(n) ? "hit" : "clean";
            logModel.addElement(new LogLine(n, lines[i], kind, byLine.getOrDefault(n, List.of())));
        }
    }

    private void refreshResults() {
        tiles.removeAll();
        cards.removeAll();
        if (logResult != null) {
            Set<Integer> hitLines = matches.stream().map(Match::line).collect(Collectors.toSet());
            int valid = logResult.events().size();
            tiles.add(tile(String.valueOf(matches.size()), "coincidencias", HIT));
            tiles.add(tile(String.valueOf(valid), "líneas válidas", CLEAN));
            tiles.add(tile(String.valueOf(logResult.malformed().size()), "línea(s) mal formada(s)", WARN));
            tiles.add(tile(String.valueOf(logResult.emptyLines()), "línea(s) vacía(s)", EMPTY));
            bar.set(hitLines.size(), valid - hitLines.size(), logResult.malformed().size(), logResult.emptyLines());
            for (Rule r : rules) {
                long c = matches.stream().filter(m -> m.ruleId().equals(r.id())).count();
                JToggleButton b = new JToggleButton("<html><b style='font-size:15px'>" + r.id() + "</b><br>" + escape(condition(r))
                        + "<br><b style='color:#0D7A73'>" + c + (c == 1 ? " línea" : " líneas") + "</b></html>");
                b.setFont(SANS.deriveFont(13f));
                b.setHorizontalAlignment(JToggleButton.LEFT);
                b.setFocusPainted(false);
                b.setSelected(r.id().equals(selectedRule));
                b.setBorder(new javax.swing.border.CompoundBorder(new LineBorder(LINE, 2, true), new EmptyBorder(10, 16, 10, 16)));
                b.addActionListener(e -> {
                    selectedRule = b.isSelected() ? r.id() : null;
                    refreshResults();
                });
                cards.add(b);
            }
            filterNote.setText(selectedRule == null ? " " : "Mostrando solo las líneas de " + selectedRule + ". Pulse la tarjeta otra vez para ver todas.");
        } else {
            bar.set(0, 0, 0, 0);
            filterNote.setText(" ");
        }
        refreshDetail();
        results.revalidate();
        results.repaint();
        frame.repaint();
    }

    private JPanel tile(String number, String label, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(new javax.swing.border.CompoundBorder(new MatteBorder(6, 0, 0, 0, color), new EmptyBorder(10, 18, 10, 18)));
        JLabel n = new JLabel(number);
        n.setFont(SANS.deriveFont(Font.BOLD, 36f));
        n.setForeground(color == EMPTY || color == CLEAN ? INK : color);
        JLabel l = new JLabel(label);
        l.setFont(SANS);
        l.setForeground(MUTED);
        p.add(n, BorderLayout.CENTER);
        p.add(l, BorderLayout.SOUTH);
        return p;
    }

    private void refreshDetail() {
        if (rules.isEmpty()) {
            detail.setText("Pulse Analizar con reglas válidas para ver aquí cada etapa.");
            return;
        }
        Rule r = rules.stream().filter(x -> x.id().equals(selectedRule)).findFirst().orElse(rules.get(0));
        String[] src = rulesArea.getText().split("\r?\n", -1);
        String ruleLine = r.line() >= 1 && r.line() <= src.length ? src[r.line() - 1] : "";
        StringBuilder sb = new StringBuilder("Regla " + r.id() + "\n\n");
        switch (selectedStage) {
            case "lex" -> {
                sb.append("El lexer corta el texto en tokens:\n\n");
                try {
                    RulesLexer lx = new RulesLexer(new StringReader(ruleLine));
                    for (Symbol s = lx.next_token(); s.sym != 0; s = lx.next_token()) {
                        sb.append(String.format("  %-10s %s%n", SymbolNames.name(s.sym), s.value == null ? "" : s.value));
                    }
                } catch (IOException | RuntimeException e) {
                    sb.append("  (no se pudo recorrer: ").append(e.getMessage()).append(")\n");
                }
            }
            case "par" -> sb.append("El parser arma el árbol de la regla:\n\n  Regla\n    id        ").append(r.id())
                    .append("\n    campo     ").append(r.field()).append("\n    operador  ").append(r.operator())
                    .append("\n    valor     ").append(r.value().text()).append("\n    nocase    ").append(r.nocase() ? "sí" : "no")
                    .append("\n    mensaje   ").append(r.message()).append('\n');
            case "sem" -> sb.append("La etapa semántica comprobó:\n\n  [hecho] el ID ").append(r.id()).append(" no se repite\n  [hecho] ")
                    .append(r.field()).append(" es un campo permitido\n  [hecho] ").append(r.field()).append(" admite ").append(r.operator())
                    .append("\n  [hecho] el tipo del valor es correcto\n");
            case "eng" -> {
                sb.append("El motor prueba la regla contra cada línea válida:\n\n");
                Set<Integer> hit = Engine.evaluate(List.of(r), logResult.events()).stream().map(Match::line).collect(Collectors.toSet());
                for (HttpEvent e : logResult.events()) {
                    sb.append(String.format("  línea %-3d %-40s %s%n", e.lineNumber(), e.uri(), hit.contains(e.lineNumber()) ? "coincidencia" : "no"));
                }
            }
            default -> sb.append(Report.format(matches, logResult.malformed(), new RunSummary(logResult.events().size(),
                    logResult.malformed().size(), logResult.emptyLines(), matches.size())));
        }
        detail.setText(sb.toString());
        detail.setCaretPosition(0);
    }

    // ---- drawing ----

    private Component renderLine(LogLine v) {
        boolean dim = selectedRule != null && !v.ruleIds().contains(selectedRule);
        String tags = v.ruleIds().stream().map(id -> "[" + id + "]").collect(Collectors.joining(" "));
        String body = v.kind().equals("empty") ? "(línea vacía)" : v.text();
        String label = v.kind().equals("mal") ? "[mal formada]" : tags;
        JLabel l = new JLabel(String.format("%3d   %-12s %s", v.number(), label, body));
        l.setFont(MONO);
        l.setOpaque(true);
        Color stripe = switch (v.kind()) {
            case "hit" -> HIT;
            case "mal" -> WARN;
            case "empty" -> EMPTY;
            case "clean" -> CLEAN;
            default -> PANEL;
        };
        l.setBackground(v.kind().equals("hit") ? HIT_BG : v.kind().equals("mal") ? WARN_BG : PANEL);
        l.setForeground(dim ? EMPTY : v.kind().equals("empty") ? MUTED : INK);
        l.setBorder(new javax.swing.border.CompoundBorder(new MatteBorder(0, 5, 0, 0, stripe), new EmptyBorder(0, 10, 0, 10)));
        return l;
    }

    private static String condition(Rule r) {
        return r.field() + " " + r.operator() + " " + r.value().text();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;");
    }

    private static JPanel row() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        return p;
    }

    private static JPanel fixed(Component c, int height) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(100, height));
        p.setMinimumSize(new Dimension(100, height));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return p;
    }

    /** Wraps a panel so it stretches to the window width with a fixed height. */
    private static final class Block extends JPanel {
        Block(Component c) {
            this(c, 0);
        }

        Block(Component c, int height) {
            super(new BorderLayout());
            setOpaque(false);
            add(c, BorderLayout.CENTER);
            if (height > 0) {
                setPreferredSize(new Dimension(100, height));
                setMinimumSize(new Dimension(100, height));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
            }
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }
    }

    /** Stacked bar: lines with a match, without, malformed, empty. */
    private static final class Bar extends JPanel {
        private int[] parts = {0, 0, 0, 0};

        Bar() {
            setOpaque(false);
        }

        void set(int hit, int clean, int bad, int empty) {
            parts = new int[] {hit, clean, bad, empty};
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int total = 0;
            for (int p : parts) {
                total += p;
            }
            Color[] colors = {HIT, CLEAN, WARN, EMPTY};
            g.setColor(LINE);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            if (total == 0) {
                return;
            }
            int x = 0;
            for (int i = 0; i < 4; i++) {
                int w = Math.round((float) getWidth() * parts[i] / total);
                g.setColor(colors[i]);
                g.fillRect(x, 0, Math.max(0, w - 3), getHeight());
                x += w;
            }
        }
    }
}
