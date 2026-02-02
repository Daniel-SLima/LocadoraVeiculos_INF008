package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.IReportPlugin;
import br.edu.ifba.inf008.model.Vehicle;
import br.edu.ifba.inf008.model.VehicleView;

import java.io.File;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.net.URLClassLoader;

public class PluginFactory {

    private static final String PLUGINS_DIR = "target/plugins";
    private static final String PACKAGE_PATH = "br.edu.ifba.inf008.plugins.";

    public static Vehicle createVehiclePlugin(String type, VehicleView v) {
        try {
            Class<?> clazz = getPluginClass(type.trim());
            Constructor<?> cons = clazz.getConstructor(int.class, String.class, String.class, double.class);
            return (Vehicle) cons.newInstance(v.getId(), v.getMake(), v.getModel(), v.getBaseRate());
        } catch (ClassNotFoundException e) {
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static IReportPlugin createReportPlugin(String name) {
        try {
            Class<?> clazz = getPluginClass(name.trim());
            return (IReportPlugin) clazz.getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException e) {
            System.out.println("Plugin de relatório não encontrado (Removido): " + name);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Class<?> getPluginClass(String name) throws Exception {
        String className = PACKAGE_PATH + name + "Plugin";
        File jarFile = new File(PLUGINS_DIR, name + "Plugin-" + name + ".jar");

        if (jarFile.exists()) {
            URL[] urls = { jarFile.toURI().toURL() };
            URLClassLoader loader = new URLClassLoader(urls, ClassLoader.getSystemClassLoader());
            return loader.loadClass(className);
        }

        throw new ClassNotFoundException("Arquivo do plugin não encontrado: " + jarFile.getAbsolutePath());
    }
}