package com.plugin.core;

import com.plugin.api.Plugin;
import com.plugin.api.PluginContext;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class MainApp {

    private final JFrame frame = new JFrame("Microkernel Swing - Demo");
    private final DefaultListModel<Plugin> model = new DefaultListModel<>();
    private final JList<Plugin> pluginList = new JList<>(model);
    private final JPanel pluginPanel = new JPanel(new BorderLayout());
    private JButton btnLoad;
    private JButton btnUnload;
    private Kernel kernel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().start());
    }

    public void start() {
        System.out.println("Start app...");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLayout(new BorderLayout());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        JPanel left = new JPanel(new BorderLayout());
        left.add(new JLabel("Plugins:"), BorderLayout.NORTH);
        pluginList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(value.getName());
            if (isSelected) {
                l.setOpaque(true);
            }
            return l;
        });
        left.add(new JScrollPane(pluginList), BorderLayout.CENTER);

        JPanel leftButtons = new JPanel();
        btnLoad = new JButton("Cargar plugins");
        btnUnload = new JButton("Descargar seleccionado");
        leftButtons.add(btnLoad);
        leftButtons.add(btnUnload);
        left.add(leftButtons, BorderLayout.SOUTH);

        split.setLeftComponent(left);
        split.setRightComponent(pluginPanel);
        frame.add(split, BorderLayout.CENTER);

        PluginContext ctx = new PluginContext() {
            @Override
            public JFrame getMainFrame() {
                return frame;
            }

            @Override
            public void publish(String topic, Object payload) {
                System.out.println("[PLUGIN MESSAGE] " + topic + " -> " + payload);
            }
        };

        kernel = new Kernel(new File("plugins"), ctx);

        btnLoad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                btnLoadActionListener(event);
            }
        });

        pluginList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                pluginListChange(event);
            }
        });

        frame.setVisible(true);
    }

    private void btnLoadActionListener(ActionEvent event) {
        model.clear();
        kernel.loadAll().forEach(plugin -> model.addElement(plugin));
    }

    private void pluginListChange(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting()) {
            pluginPanel.removeAll();
            Plugin pluginSelected = pluginList.getSelectedValue();
            if (pluginSelected != null && pluginSelected.getUI() != null) {
                pluginPanel.add(pluginSelected.getUI(), BorderLayout.CENTER);
            }
            pluginPanel.revalidate();
            pluginPanel.repaint();
        }
    }
    
}
