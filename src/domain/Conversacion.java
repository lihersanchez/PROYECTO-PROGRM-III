package domain;

import java.util.ArrayList;
import db.GestorBD;
import gui.PanelChat;

public class Conversacion {

    private int id;
    private Articulo articulo;
    private Usuario comprador;
    private Usuario vendedor;
    private ArrayList<Mensaje> mensajes = new ArrayList<>();
    private ArrayList<PanelChat> paneles = new ArrayList<>();

    public Conversacion(Articulo articulo, Usuario comprador) {
        this(0, articulo, comprador);
    }

    public Conversacion(int id, Articulo articulo, Usuario comprador) {
        this.id = id;
        this.articulo = articulo;
        this.comprador = comprador;
        this.vendedor = articulo.getVendedor();
    }

    public void enviarMensaje(Usuario emisor, String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return;
        }
        // Creo el mensaje y lo guardo en la lista de esta conversacion
        Mensaje mensaje = new Mensaje(emisor, texto.trim());
        mensajes.add(mensaje);
        if (id > 0) {
            GestorBD.insertarMensaje(id, mensaje);
        }

        // Actualizo todos los paneles que tienen abierta esta conversacion
        for (PanelChat panel : paneles) {
            panel.actualizarHistorial();
        }
    }

    public void agregarMensajeCargado(Mensaje mensaje) {
        mensajes.add(mensaje);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void agregarPanel(PanelChat panel) {
        paneles.add(panel);
    }

    public void quitarPanel(PanelChat panel) {
        paneles.remove(panel);
    }

    public ArrayList<Mensaje> getMensajes() {
        return mensajes;
    }

    public Articulo getArticulo() {
        return articulo;
    }

    public Usuario getComprador() {
        return comprador;
    }

    public Usuario getVendedor() {
        return vendedor;
    }
}
