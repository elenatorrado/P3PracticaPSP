package es.stuium.practica3psp;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class Servidor extends JFrame implements ActionListener 
{
	private static final long serialVersionUID = 1L;
	static ServerSocket servidor;
	static final int PUERTO = 44444;
	static int CONEXIONES = 0;
	static int ACTUALES = 0;
	static int MAXIMO = 3;
	static JTextField mensaje = new JTextField("");
	static JTextField mensaje2 = new JTextField("");
	private JScrollPane scrollpane1;
	static JTextArea textarea;
	JButton salir = new JButton("Salir");
	static Socket[] tabla = new Socket[MAXIMO];
	
	public Servidor()
	{
		// Título de la ventana
        super("VENTANA DEL SERVIDOR DE CHAT");

        // Layout absoluto
        setLayout(null);

        // Fondo rosa del JFrame
        getContentPane().setBackground(Color.CYAN);

        // Inicializamos componentes
        mensaje = new JTextField();
        mensaje2 = new JTextField();
        textarea = new JTextArea();
        scrollpane1 = new JScrollPane(textarea);
        salir = new JButton("Salir");

        // Configuramos JTextField y JTextArea con fondo rosa
        mensaje.setBackground(Color.CYAN);
        mensaje2.setBackground(Color.CYAN);
        textarea.setBackground(Color.CYAN);

        // Color del texto
        mensaje.setForeground(Color.BLACK);
        mensaje2.setForeground(Color.BLACK);
        textarea.setForeground(Color.BLACK);

        // Hacemos que los JTextField y JTextArea no sean editables
        mensaje.setEditable(false);
        mensaje2.setEditable(false);
        textarea.setEditable(false);

        // Posicionamiento de los componentes
        mensaje.setBounds(10, 10, 400, 30);
        mensaje2.setBounds(10, 348, 400, 30);
        scrollpane1.setBounds(10, 50, 400, 300);
        salir.setBounds(420, 10, 100, 30);

        // Añadimos componentes al JFrame
        add(mensaje);
        add(mensaje2);
        add(scrollpane1);
        add(salir);

        // Botón salir
        salir.addActionListener(this);

        // Cierre de ventana
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Tamaño y visibilidad de la ventana
        setSize(550, 430);
        setLocationRelativeTo(null); // Centrar ventana
        setVisible(true);
	}
	public static void main(String args[]) throws Exception
	{
		// Desde el main se inicia el servidor
		// y las variables y se prepara la pantalla
		servidor = new ServerSocket(PUERTO);
		System.out.println("Servidor iniciado...");
		Servidor pantalla = new Servidor();
		pantalla.setBounds(0, 0, 540, 450);
		pantalla.setVisible(true);
		mensaje.setText("Número de conexiones actuales: " + 0);
		// Se usa un bucle para controlar el número de conexiones.Espera dicha conexion
		while(CONEXIONES < MAXIMO)
		{
			Socket socket;
			try
			{
				socket = servidor.accept();
			}
			catch (SocketException sex)
			{
				// Sale por aquí si pulsamos el botón salir
				break;
			}
			// El socket creado se añade y guarda  a la tabla,
			
			tabla[CONEXIONES] = socket;
			CONEXIONES++;
			ACTUALES++;
			HiloServidor hilo = new HiloServidor(socket);
			hilo.start();
		}
		// Si se alcanzan 3 conexiones o se pulsa el botón Salir,
		// el programa se sale del bucle.
		// Al pulsar Salir se cierra el ServerSocket
		// lo que provoca una excepción (SocketException)
		// en la sentencia accept(), la excepción se captura
		// y se ejecuta un break para salir del bucle
		if(!servidor.isClosed())
		{
			try
			{
				mensaje2.setForeground(Color.red);
				mensaje2.setText("Máximo Nº de conexiones establecidas: " + CONEXIONES);
				servidor.close();
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
			}
		}
		else
		{
			System.out.println("Servidor finalizado...");
		}
	}
	public void actionPerformed(ActionEvent e)
	{
		if(e.getSource()==salir)
		{
			try
			{
				servidor.close();
			}
			catch(IOException ex)
			{
				ex.printStackTrace();
			}
			System.exit(0);
		}
	}

}