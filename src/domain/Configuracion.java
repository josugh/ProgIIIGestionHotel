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

	//Ruta del fichero de la base de datos (por defecto hotel.db)
	public static String rutaBaseDatos() {
		return PROPIEDADES.getProperty("bd.ruta", "hotel.db").trim();
	}

	//Segundos que dura la limpieza de una habitación (por defecto 10)
	public static int segundosLimpieza() {
		return entero("limpieza.segundos", 10);
	}

	//Porcentaje de descuento para clientes frecuentes (por defecto 10)
	public static int descuentoFrecuente() {
		return entero("descuento.frecuente", 10);
	}

	//Configurar el log: mensajes sin fecha en la consola y con fecha en el fichero logs/hotel.log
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

	//Leer config.properties; si no existe se usan los valores por defecto
	private static Properties cargar() {
		Properties propiedades = new Properties();
		try (InputStream entrada = new FileInputStream(FICHERO)) {
			propiedades.load(entrada);
		} catch (IOException e) {
			Logger.getLogger(Configuracion.class.getName()).warning("No se ha encontrado " + FICHERO + ", se usan los valores por defecto");
		}
		return propiedades;
	}

	//Leer un número de la configuración o devolver el valor por defecto si no es válido
	private static int entero(String clave, int porDefecto) {
		try {
			return Integer.parseInt(PROPIEDADES.getProperty(clave, String.valueOf(porDefecto)).trim());
		} catch (NumberFormatException e) {
			return porDefecto;
		}
	}

	private static class FormatoConsola extends Formatter {

		//Formato de la consola: nivel y mensaje, y el error completo si lo hay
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