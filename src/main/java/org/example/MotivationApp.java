package org.example;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class MotivationApp extends JFrame {
    private java.util.List<Quote> quotes;
    private Random random;
    private JTextArea quoteArea;
    private JLabel authorLabel;
    private JPanel tagsPanel;
    private JTextArea hintArea;
    private JComboBox<String> moodCombo;
    private Map<String, Quote> dailyQuotes;
    private JPanel quoteContainer;
    private JLabel emojiLabel;

    // Современная цветовая схема
    private final Color BG_PRIMARY = new Color(18, 22, 36);      // Темно-синий фон
    private final Color BG_SECONDARY = new Color(28, 35, 52);   // Чуть светлее
    private final Color BG_CARD = new Color(38, 45, 65);        // Для карточек
    private final Color ACCENT_PURPLE = new Color(147, 112, 219); // Фиолетовый
    private final Color ACCENT_BLUE = new Color(100, 181, 246);   // Голубой
    private final Color ACCENT_GREEN = new Color(129, 199, 132);  // Зеленый
    private final Color ACCENT_ORANGE = new Color(255, 171, 145); // Оранжевый
    private final Color ACCENT_PINK = new Color(244, 143, 177);   // Розовый
    private final Color TEXT_PRIMARY = new Color(255, 255, 255);  // Белый
    private final Color TEXT_SECONDARY = new Color(180, 190, 210); // Светло-серый

    public MotivationApp() {
        this.quotes = new ArrayList<>();
        this.random = new Random();
        this.dailyQuotes = new HashMap<>();

        initializeQuotes();
        setupUI();
        showRandomQuote();
    }

    private void setupUI() {
        setTitle("🌟 Мотивационный компас");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);
        setUndecorated(true);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, BG_PRIMARY,
                        getWidth(), getHeight(), BG_SECONDARY
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2d.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setContentPane(mainPanel);

        JPanel topPanel = createHeaderPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = createQuotePanel();
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        addDragSupport(mainPanel);

        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("🌟 МОТИВАЦИОННЫЙ КОМПАС 🌟");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Мудрые слова для любого настроения");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(subtitleLabel);

        JButton closeButton = new JButton("✕");
        closeButton.setFont(new Font("Arial", Font.BOLD, 18));
        closeButton.setForeground(TEXT_SECONDARY);
        closeButton.setBackground(new Color(60, 70, 90));
        closeButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> System.exit(0));

        closeButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                closeButton.setBackground(new Color(200, 60, 60));
                closeButton.setForeground(Color.WHITE);
            }

            public void mouseExited(MouseEvent e) {
                closeButton.setBackground(new Color(60, 70, 90));
                closeButton.setForeground(TEXT_SECONDARY);
            }
        });

        panel.add(titlePanel, BorderLayout.CENTER);
        panel.add(closeButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createQuotePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);

        JPanel emojiPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        emojiPanel.setOpaque(false);

        emojiLabel = new JLabel("💭");
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        emojiLabel.setForeground(ACCENT_PURPLE);
        emojiPanel.add(emojiLabel);

        panel.add(emojiPanel, BorderLayout.NORTH);

        quoteContainer = new JPanel(new BorderLayout(15, 15));
        quoteContainer.setBackground(BG_CARD);
        quoteContainer.setBorder(BorderFactory.createCompoundBorder(
                new DropShadowBorder(),
                BorderFactory.createEmptyBorder(30, 35, 30, 35)
        ));

        quoteArea = new JTextArea();
        quoteArea.setFont(new Font("Georgia", Font.BOLD, 22));
        quoteArea.setForeground(TEXT_PRIMARY);
        quoteArea.setBackground(BG_CARD);
        quoteArea.setLineWrap(true);
        quoteArea.setWrapStyleWord(true);
        quoteArea.setEditable(false);
        quoteArea.setBorder(BorderFactory.createEmptyBorder());
        quoteContainer.add(quoteArea, BorderLayout.CENTER);

        authorLabel = new JLabel();
        authorLabel.setFont(new Font("Georgia", Font.ITALIC, 18));
        authorLabel.setForeground(ACCENT_BLUE);
        authorLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        authorLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        quoteContainer.add(authorLabel, BorderLayout.SOUTH);

        panel.add(quoteContainer, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        hintArea = new JTextArea();
        hintArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        hintArea.setForeground(ACCENT_GREEN);
        hintArea.setBackground(new Color(BG_CARD.getRed(), BG_CARD.getGreen(), BG_CARD.getBlue(), 180));
        hintArea.setLineWrap(true);
        hintArea.setWrapStyleWord(true);
        hintArea.setEditable(false);
        hintArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(ACCENT_GREEN.getRed(), ACCENT_GREEN.getGreen(), ACCENT_GREEN.getBlue(), 50)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        infoPanel.add(hintArea);

        tagsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tagsPanel.setOpaque(false);
        infoPanel.add(tagsPanel);

        panel.add(infoPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel moodPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        moodPanel.setOpaque(false);

        JLabel moodLabel = new JLabel("🎯 Твое настроение:");
        moodLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        moodLabel.setForeground(TEXT_SECONDARY);

        String[] moods = {
                "<html><b>😊</b> Весело</html>",
                "<html><b>😔</b> Грустно</html>",
                "<html><b>🌅</b> Утро</html>",
                "<html><b>💼</b> Работа</html>",
                "<html><b>❤️</b> Любовь</html>",
                "<html><b>🔥</b> Мотивация</html>",
                "<html><b>🤔</b> Жизнь</html>"
        };

        moodCombo = new JComboBox<>(moods);
        moodCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        moodCombo.setBackground(BG_CARD);
        moodCombo.setForeground(TEXT_PRIMARY);
        moodCombo.setBorder(BorderFactory.createLineBorder(ACCENT_PURPLE));
        ((JComponent) moodCombo.getRenderer()).setOpaque(true);
        moodCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBackground(isSelected ? ACCENT_PURPLE : BG_CARD);
                c.setForeground(TEXT_PRIMARY);
                return c;
            }
        });

        JButton moodButton = createStyledButton("Получить", ACCENT_PURPLE, 120);
        moodButton.addActionListener(e -> showQuoteByMood());

        moodPanel.add(moodLabel);
        moodPanel.add(moodCombo);
        moodPanel.add(moodButton);

        panel.add(moodPanel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        buttonPanel.setOpaque(false);

        buttonPanel.add(createStyledButton("🎲 Случайная", new Color(70, 130, 180), 140));
        buttonPanel.add(createStyledButton("📅 Цитата дня", new Color(60, 160, 120), 140));
        buttonPanel.add(createStyledButton("🔍 Поиск", new Color(180, 110, 150), 120));
        buttonPanel.add(createStyledButton("⚡ Вдохновить", new Color(200, 100, 100), 130));

        for (Component comp : buttonPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (btn.getText().contains("Случайная")) {
                    btn.addActionListener(e -> showRandomQuote());
                } else if (btn.getText().contains("Цитата дня")) {
                    btn.addActionListener(e -> showDailyQuote());
                } else if (btn.getText().contains("Поиск")) {
                    btn.addActionListener(e -> showSearchDialog());
                } else if (btn.getText().contains("Вдохновить")) {
                    btn.addActionListener(e -> showInspireAnimation());
                }
            }
        }

        panel.add(buttonPanel);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor, int width) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, bgColor,
                        0, getHeight(), bgColor.darker()
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawRoundRect(0, 2, getWidth() - 1, getHeight() - 1, 15, 15);

                g2d.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, 45));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(255, 255, 200));
                button.setFont(new Font("Segoe UI", Font.BOLD, 15));
            }

            public void mouseExited(MouseEvent e) {
                button.setForeground(Color.WHITE);
                button.setFont(new Font("Segoe UI", Font.BOLD, 14));
            }
        });

        return button;
    }

    private void addDragSupport(JPanel panel) {
        final Point[] offset = {null};

        panel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (offset[0] != null) {
                    Point current = e.getLocationOnScreen();
                    setLocation(current.x - offset[0].x, current.y - offset[0].y);
                }
            }
        });
    }

    private void showQuote(Quote quote) {
        Timer timer = new Timer(30, new ActionListener() {
            float opacity = 1.0f;

            @Override
            public void actionPerformed(ActionEvent e) {
                opacity -= 0.1f;
                quoteContainer.setBackground(new Color(
                        BG_CARD.getRed(),
                        BG_CARD.getGreen(),
                        BG_CARD.getBlue(),
                        (int) (255 * opacity)
                ));

                if (opacity <= 0) {
                    ((Timer) e.getSource()).stop();

                    quoteArea.setText("\"" + quote.getText() + "\"");
                    authorLabel.setText("— " + quote.getAuthor());

                    updateEmoji(quote.getTags());

                    if (quote.getContextHint() != null && !quote.getContextHint().isEmpty()) {
                        hintArea.setText("💡 " + quote.getContextHint());
                    } else {
                        hintArea.setText("💭 Нет подсказки");
                    }

                    tagsPanel.removeAll();
                    for (String tag : quote.getTags()) {
                        JLabel tagLabel = new JLabel("#" + tag);
                        tagLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                        tagLabel.setForeground(ACCENT_ORANGE);
                        tagLabel.setBackground(new Color(ACCENT_ORANGE.getRed(), ACCENT_ORANGE.getGreen(), ACCENT_ORANGE.getBlue(), 30));
                        tagLabel.setOpaque(true);
                        tagLabel.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(ACCENT_ORANGE.getRed(), ACCENT_ORANGE.getGreen(), ACCENT_ORANGE.getBlue(), 100), 1),
                                BorderFactory.createEmptyBorder(5, 12, 5, 12)
                        ));
                        tagsPanel.add(Box.createRigidArea(new Dimension(5, 0)));
                        tagsPanel.add(tagLabel);
                    }
                    tagsPanel.revalidate();
                    tagsPanel.repaint();

                    Timer fadeIn = new Timer(30, new ActionListener() {
                        float opacity = 0.0f;

                        @Override
                        public void actionPerformed(ActionEvent e2) {
                            opacity += 0.1f;
                            quoteContainer.setBackground(new Color(
                                    BG_CARD.getRed(),
                                    BG_CARD.getGreen(),
                                    BG_CARD.getBlue(),
                                    (int) (255 * opacity)
                            ));

                            if (opacity >= 1.0) {
                                ((Timer) e2.getSource()).stop();
                            }
                        }
                    });
                    fadeIn.start();
                }
            }
        });
        timer.start();
    }

    private void updateEmoji(String[] tags) {
        String emoji = "💭";
        for (String tag : tags) {
            switch (tag) {
                case "юмор":
                    emoji = "😄";
                    break;
                case "утешение":
                    emoji = "🕊️";
                    break;
                case "утро":
                    emoji = "🌅";
                    break;
                case "работа":
                    emoji = "💼";
                    break;
                case "любовь":
                    emoji = "❤️";
                    break;
                case "мотивация":
                    emoji = "⚡";
                    break;
                case "жизнь":
                    emoji = "🌿";
                    break;
                case "успех":
                    emoji = "🏆";
                    break;
                case "время":
                    emoji = "⏳";
                    break;
                case "философия":
                    emoji = "🤔";
                    break;
            }
        }
        emojiLabel.setText(emoji);
    }

    private void showRandomQuote() {
        Quote quote = quotes.get(random.nextInt(quotes.size()));
        showQuote(quote);
    }

    private void showQuoteByMood() {
        String selected = (String) moodCombo.getSelectedItem();
        String mood = mapMoodToTag(selected);

        List<Quote> moodQuotes = new ArrayList<>();
        for (Quote q : quotes) {
            for (String tag : q.getTags()) {
                if (tag.equalsIgnoreCase(mood)) {
                    moodQuotes.add(q);
                    break;
                }
            }
        }

        if (!moodQuotes.isEmpty()) {
            showQuote(moodQuotes.get(random.nextInt(moodQuotes.size())));
        } else {
            showRandomQuote();
        }
    }

    private void showDailyQuote() {
        String today = java.time.LocalDate.now().toString();

        if (!dailyQuotes.containsKey(today)) {
            Quote quote = quotes.get(random.nextInt(quotes.size()));
            dailyQuotes.put(today, quote);
        }

        showQuote(dailyQuotes.get(today));
    }

    private void showSearchDialog() {
        JDialog dialog = new JDialog(this, "🔍 Поиск по теме", true);
        dialog.setSize(450, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setUndecorated(true);

        JPanel panel = new JPanel(new BorderLayout(15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(BG_PRIMARY);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.dispose();
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🔍 Выбери тему");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        Set<String> tags = new HashSet<>();
        for (Quote q : quotes) {
            tags.addAll(Arrays.asList(q.getTags()));
        }
        List<String> sortedTags = new ArrayList<>(tags);
        Collections.sort(sortedTags);

        JList<String> tagList = new JList<>(sortedTags.toArray(new String[0]));
        tagList.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagList.setBackground(BG_CARD);
        tagList.setForeground(TEXT_PRIMARY);
        tagList.setSelectionBackground(ACCENT_PURPLE);
        tagList.setBorder(BorderFactory.createLineBorder(ACCENT_PURPLE));

        JScrollPane scrollPane = new JScrollPane(tagList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_CARD);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setOpaque(false);

        JButton searchButton = createStyledButton("Найти", ACCENT_PURPLE, 100);
        searchButton.addActionListener(e -> {
            String selectedTag = tagList.getSelectedValue();
            if (selectedTag != null) {
                dialog.dispose();
                showQuotesByTag(selectedTag);
            }
        });

        JButton cancelButton = createStyledButton("Отмена", new Color(150, 150, 150), 100);
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(searchButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showQuotesByTag(String tag) {
        List<Quote> found = new ArrayList<>();
        for (Quote q : quotes) {
            for (String t : q.getTags()) {
                if (t.equalsIgnoreCase(tag)) {
                    found.add(q);
                    break;
                }
            }
        }

        if (found.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "😕 Нет цитат по теме: " + tag,
                    "Результаты поиска",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "📚 Цитаты по теме: " + tag, true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setUndecorated(true);

        JPanel panel = new JPanel(new BorderLayout(15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(BG_PRIMARY);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.dispose();
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (Quote q : found) {
            listModel.addElement("📌 " + q.getText() + "\n   — " + q.getAuthor());
        }

        JList<String> quoteList = new JList<>(listModel);
        quoteList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        quoteList.setBackground(BG_CARD);
        quoteList.setForeground(TEXT_PRIMARY);
        quoteList.setSelectionBackground(ACCENT_PURPLE);

        JScrollPane scrollPane = new JScrollPane(quoteList);
        scrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_PURPLE));
        scrollPane.getViewport().setBackground(BG_CARD);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setOpaque(false);

        JButton selectButton = createStyledButton("Показать", ACCENT_PURPLE, 120);
        selectButton.addActionListener(e -> {
            int index = quoteList.getSelectedIndex();
            if (index >= 0) {
                showQuote(found.get(index));
                dialog.dispose();
            }
        });

        JButton cancelButton = createStyledButton("Закрыть", new Color(150, 150, 150), 100);
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showInspireAnimation() {
        Timer timer = new Timer(200, new ActionListener() {
            int count = 0;
            String[] messages = {
                    "<html><h1>✨</h1> Анализирую твою ауру...</html>",
                    "<html><h1>🔮</h1> Спрашиваю вселенную...</html>",
                    "<html><h1>📡</h1> Ловлю космические сигналы...</html>",
                    "<html><h1>💭</h1> Собираю мудрость веков...</html>"
            };
            String[] emojis = {"✨", "🔮", "📡", "💭"};

            @Override
            public void actionPerformed(ActionEvent e) {
                if (count < messages.length) {
                    quoteArea.setText(messages[count]);
                    emojiLabel.setText(emojis[count]);
                    authorLabel.setText("");
                    hintArea.setText("");
                    tagsPanel.removeAll();
                    tagsPanel.revalidate();
                    tagsPanel.repaint();
                    count++;
                } else {
                    ((Timer) e.getSource()).stop();
                    showRandomQuote();
                }
            }
        });
        timer.start();
    }

    private String mapMoodToTag(String mood) {
        if (mood.contains("Весело")) return "юмор";
        if (mood.contains("Грустно")) return "утешение";
        if (mood.contains("Утро")) return "утро";
        if (mood.contains("Работа")) return "работа";
        if (mood.contains("Любовь")) return "любовь";
        if (mood.contains("Мотивация")) return "мотивация";
        if (mood.contains("Жизнь")) return "жизнь";
        return "мотивация";
    }

    private class DropShadowBorder implements Border {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (int i = 0; i < 5; i++) {
                g2d.setColor(new Color(0, 0, 0, 20 * i));
                g2d.drawRoundRect(
                        x - i, y - i,
                        width + i * 2 - 1, height + i * 2 - 1,
                        15 + i, 15 + i
                );
            }
            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(5, 5, 5, 5);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    private void initializeQuotes() {
        // ============ МОТИВАЦИЯ ============
        quotes.add(new Quote(
                "Самое трудное - это решение действовать, остальное зависит только от упорства",
                "Амелия Эрхарт",
                new String[]{"мотивация", "действие", "утро"},
                "Идеально подходит, когда долго откладываешь важное дело"
        ));

        quotes.add(new Quote(
                "Гений состоит из 1% вдохновения и 99% пота",
                "Томас Эдисон",
                new String[]{"мотивация", "работа", "учеба"},
                "Если кажется, что ничего не получается - просто нужно продолжать"
        ));

        quotes.add(new Quote(
                "Упади семь раз, встань восемь",
                "Японская пословица",
                new String[]{"мотивация", "сила духа", "неудача"},
                "Лучшее лекарство, когда потерпел неудачу"
        ));

        // ============ ЖИЗНЕННЫЕ ============
        quotes.add(new Quote(
                "Жизнь - это то, что с тобой происходит, пока ты строишь планы",
                "Джон Леннон",
                new String[]{"жизнь", "философия", "спонтанность"},
                "Напомнит наслаждаться моментом, если слишком зациклился на планах"
        ));

        quotes.add(new Quote(
                "Жизнь - как езда на велосипеде. Чтобы сохранить равновесие, ты должен двигаться",
                "Альберт Эйнштейн",
                new String[]{"жизнь", "движение", "юмор"},
                "Напоминание не застаиваться на месте"
        ));

        // ============ УТРЕННИЕ ============
        quotes.add(new Quote(
                "Каждое утро мы рождаемся заново. А то, что мы делаем сегодня, важнее всего",
                "Будда",
                new String[]{"утро", "осознанность", "мотивация"},
                "Отличный старт дня - напоминание о силе настоящего момента"
        ));

        // ============ УТЕШЕНИЕ ============
        quotes.add(new Quote(
                "Тьма не может прогнать тьму - на это способен только свет. Ненависть не может прогнать ненависть - на это способна только любовь",
                "Мартин Лютер Кинг",
                new String[]{"утешение", "грусть", "любовь"},
                "Когда мир кажется жестоким, вспомни, что добро всегда сильнее"
        ));

        // ============ РАБОТА ============
        quotes.add(new Quote(
                "Выбери работу, которую ты любишь, и тебе не придется работать ни дня в своей жизни",
                "Конфуций",
                new String[]{"работа", "призвание", "мотивация"},
                "Задумайся: приносит ли твое дело радость?"
        ));

        // ============ ЛЮБОВЬ ============
        quotes.add(new Quote(
                "Любить - это не значит смотреть друг на друга, любить - значит вместе смотреть в одном направлении",
                "Антуан де Сент-Экзюпери",
                new String[]{"любовь", "отношения", "дружба"},
                "О том, что настоящая близость - это общие цели"
        ));

        // ============ УСПЕХ ============
        quotes.add(new Quote(
                "Успех - это способность идти от поражения к поражению, не теряя энтузиазма",
                "Уинстон Черчилль",
                new String[]{"успех", "мотивация", "сила духа"},
                "Когда кажется, что всё против тебя"
        ));

        // ============ ВРЕМЯ ============
        quotes.add(new Quote(
                "Время не ждет, и возможно, все, что у нас есть - это настоящее",
                "Лев Толстой",
                new String[]{"время", "жизнь", "философия"},
                "Напоминание ценить каждый момент"
        ));

        // ============ ЮМОР ============
        quotes.add(new Quote(
                "Никогда не откладывай на завтра то, что можно сделать послезавтра",
                "Марк Твен",
                new String[]{"юмор", "лень", "жизнь"},
                "Для тех, кто слишком серьезно относится к продуктивности"
        ));
    }
}

// Вспомогательный класс для красивых теней
class ShadowBorder implements Border {
    private int shadowSize = 5;

    public ShadowBorder(int size) {
        this.shadowSize = size;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int i = 0; i < shadowSize; i++) {
            g2d.setColor(new Color(0, 0, 0, 20 * (i + 1)));
            g2d.drawRoundRect(
                    x - i, y - i,
                    width + i * 2 - 1, height + i * 2 - 1,
                    20 + i, 20 + i
            );
        }
        g2d.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(shadowSize, shadowSize, shadowSize, shadowSize);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}