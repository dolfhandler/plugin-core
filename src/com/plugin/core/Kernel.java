package com.plugin.core;

import com.plugin.api.Plugin;
import com.plugin.api.PluginContext;
import java.io.File;
import java.io.FileFilter;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class Kernel {

    private final File pluginsDir;
    private final PluginContext context;

    private final Map<Plugin, ClassLoader> loaded = new LinkedHashMap<>();

    public Kernel(File pluginsDir, PluginContext context) {
        this.pluginsDir = pluginsDir;
        this.context = context;
    }

    public List<Plugin> loadAll() {
        System.out.println("Begin load plugins...");

        List<Plugin> found = new ArrayList<>();
        if (!pluginsDir.exists()) {
            pluginsDir.mkdirs();
        }

        File[] jars = pluginsDir.listFiles(new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                return pathname.isFile()
                        && pathname.getName()
                                .toLowerCase()
                                .endsWith(".jar");
            }
        });

        if (jars == null) {
            return found;
        }

        try {
            for (File jar : jars) {
                URL jarUrl = jar.toURI().toURL();
                URLClassLoader classLoader = new URLClassLoader(
                        new URL[]{jarUrl},
                        this.getClass().getClassLoader()
                );

                Properties properties = new Properties();

                URL propUrl = classLoader.findResource("plugin.properties");
                if (propUrl == null) {
                    continue;
                }
                properties.load(propUrl.openStream());
                String impl = properties.getProperty("plugin.class");
                if (impl == null) {
                    continue;
                }

                Class<?> c = classLoader.loadClass(impl);
                Object inst = c.getDeclaredConstructor().newInstance();
                if (inst instanceof Plugin) {
                    Plugin plugin = (Plugin) inst;
                    plugin.start(context);
                    loaded.put(plugin, classLoader);
                    found.add(plugin);
                }
            }
        } catch (Exception ex) {
            System.out.println("Error = " + ex.getMessage());
        } finally {
            System.out.println("End load plugins...");
            return found;
        }
    }

    public void unload(Plugin plugin) {
        try {
            plugin.stop();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            loaded.remove(plugin);
        }
    }

}
