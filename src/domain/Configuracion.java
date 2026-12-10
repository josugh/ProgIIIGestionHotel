package domain;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Properties;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.StreamHandler;

public class Configuracion {

	private static final String FICHERO = "resources/config.properties";

	private static final Properties PROPIEDADES = cargar();

	private static Properties cargar() {
		Properties propiedades = new Properties();
		try (InputStream entrada = new FileInputStream(FICHERO)) {
			propiedades.load(entrada);
		} catch (IOException e) {
			Logger.getLogger(Configuracion.class.getName()).warning("No se ha encontrado " + FICHERO + ", se usan los valores por defecto");
		}
		return propiedades;
	}

	private static int entero(String clave, int porDefecto) {
		try {
			return Integer.parseInt(PROPIEDADES.getProperty(clave, String.valueOf(porDefecto)).trim());
		} catch (NumberFormatException e) {
			return porDefecto;
		}
	}

	public static String rutaBaseDatos() {
		return PROPIEDADES.getProperty("bd.ruta", "hotel.db").trim();
	}

	public static int segundosLimpieza() {
		return entero("limpieza.segundos", 10);
	}

	public static int descuentoFrecuente() {
		return entero("descuento.frecuente", 10);
	}

	public static void iniciarLog() {
		Logger raiz = Logger.getLogger("");
		raiz.setLevel(Level.INFO);
		for (Handler h : raiz.getHandlers()) {
			if (h instanceof ConsoleHandler) {
				raiz.removeHandler(h);
			}
		}
		raiz.addHandler(new StreamHandler(System.out, new FormatoConsola()) {
			@Override
			public synchronized void publish(LogRecord registro) {
				super.publish(registro);
				flush();
			}
		});
		String ruta = PROPIEDADES.getProperty("log.fichero", "logs/hotel.log").trim();
		try {
			File fichero = new File(ruta);
			if (fichero.getParentFile() != null) {
				fichero.getParentFile().mkdirs();
			}
			FileHandler manejador = new FileHandler(ruta, true);
			manejador.setFormatter(new SimpleFormatter());
			raiz.addHandler(manejador);
		} catch (IOException e) {
			Logger.getLogger(Configuracion.class.getName()).log(Level.WARNING, "No se ha podido abrir el fichero de log", e);
		}
	}

	private static class FormatoConsola extends Formatter {

		@Override
		public String format(LogRecord registro) {
			String texto = registro.getLevel().getLocalizedName() + ": " + formatMessage(registro) + System.lineSeparator();
			if (registro.getThrown() != null) {
				StringWriter error = new StringWriter();
				registro.getThrown().printStackTrace(new PrintWriter(error));
				texto += error;
			}
			return texto;
		}
	}
}