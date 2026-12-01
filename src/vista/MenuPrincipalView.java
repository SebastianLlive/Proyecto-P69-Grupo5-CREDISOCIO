package vista;

import controlador.Controlador;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.*;

public class MenuPrincipalView extends JPanel implements ActionListener {
    private final Controlador control;
    private final JPanel pagina = new JPanel(new BorderLayout(16,16));
    private final JPanel menu = new JPanel(new GridLayout(0,1,0,5));
    private final JPanel detalle = new JPanel(new BorderLayout(10,10));
    private final JTextField consulta = new JTextField();
    private final JTextField cedula = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField apellidos = new JTextField();
    private final JPasswordField clave = new JPasswordField();
    private final JTextField monto = new JTextField();
    private final JTextField plazo = new JTextField("6");
    private final JLabel seleccionado = new JLabel();
    private String id="", persona="", seccion="Inicio";
    private final String[] columnasAportes={"Socio","Fecha","USD"};
    private final String[] columnasCreditos={"Socio","Fecha","USD","Meses","Estado"};
    private final String[] columnasCuotas={"Nº","Vence","Cuota","Interés","Capital","Saldo","Estado"};

    public MenuPrincipalView(Controlador control) {
        super(new BorderLayout());
        this.control=control;
        if(esSocio()) { id=control.getUsuario(); persona=id; }
        JPanel lateral=new JPanel(new BorderLayout(0,24));
        lateral.setBackground(Tema.AZUL_OSCURO);
        lateral.setPreferredSize(new Dimension(208,600));
        lateral.setBorder(BorderFactory.createEmptyBorder(26,16,20,16));
        JLabel marca=new JLabel("CrediSocio");
        marca.setFont(Tema.TITULO); marca.setForeground(Color.WHITE);
        lateral.add(marca,BorderLayout.NORTH);
        menu.setOpaque(false);
        for(String s:new String[]{"Inicio","Socios","Aportes","Créditos","Pagos","Estado de cuenta"}) {
            if(s.equals("Socios") && !esAdmin()) continue;
            if(esSocio() && (s.equals("Pagos") || s.equals("Aportes"))) continue;
            menu.add(boton(s,Tema.AZUL_OSCURO));
        }
        JPanel centro=new JPanel(new BorderLayout()); centro.setOpaque(false);
        centro.add(menu,BorderLayout.NORTH); lateral.add(centro);
        JPanel pie=new JPanel(new GridLayout(0,1,4,6)); pie.setOpaque(false);
        JLabel perfil=new JLabel(control.getUsuario()+" · "+control.getRol()); perfil.setForeground(Color.WHITE);
        pie.add(perfil); pie.add(boton("Cerrar sesión",Tema.ROJO)); lateral.add(pie,BorderLayout.SOUTH);
        add(lateral,BorderLayout.WEST);
        pagina.setBackground(Tema.FONDO); pagina.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        add(pagina);
        mostrar();
    }
    private boolean esAdmin(){return control.getRol().equals("Administrador");}
    private boolean esSocio(){return control.getRol().equals("Socio");}
    private JButton boton(String texto, Color color){
        JButton b=Tema.crearBoton(texto,color); b.addActionListener(this); return b;
    }
    private JPanel tarjeta(){
        JPanel p=new JPanel(new BorderLayout(8,10)); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16)); return p;
    }
    private JTable tabla(String[] columnas,List<String[]> filas){
        DefaultTableModel modelo=new DefaultTableModel(columnas,0);
        for(String[] fila:filas) modelo.addRow(fila);
        JTable t=new JTable(modelo); t.setDefaultEditor(Object.class,null); t.setRowHeight(28);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setBackground(Tema.AZUL_OSCURO); t.getTableHeader().setForeground(Color.WHITE);
        return t;
    }
    private void mostrar(){
        try {
            pagina.removeAll();
            for(Component c:menu.getComponents()) {
                JButton b=(JButton)c; b.setBackground(b.getText().equals(seccion)?Tema.AZUL:Tema.AZUL_OSCURO);
            }
            pagina.add(Tema.crearTitulo(seccion.equals("Inicio")?"Bienvenido, "+control.getUsuario():seccion),BorderLayout.NORTH);
            if(seccion.equals("Inicio")) inicio();
            else {
                JPanel columnas=new JPanel(new BorderLayout(16,0)); columnas.setOpaque(false);
                JPanel form=tarjeta(); form.setPreferredSize(new Dimension(295,400));
                JPanel campos=new JPanel(new GridLayout(0,1,4,5)); campos.setOpaque(false);
                if(seccion.equals("Socios")) {
                    campo(campos,"Cédula",cedula); campo(campos,"Nombres",nombre);
                    campo(campos,"Apellidos",apellidos); campo(campos,"Clave inicial",clave);
                    campos.add(boton("Registrar socio",Tema.AZUL));
                } else {
                    campos.add(new JLabel("Socio seleccionado")); campos.add(seleccionado);
                    if(seccion.equals("Aportes") || (seccion.equals("Créditos") && (esAdmin() || esSocio()))){
                        campo(campos,"Monto (USD)",monto);
                        if(seccion.equals("Créditos")) campo(campos,"Plazo en meses (3–24)",plazo);
                        campos.add(boton(seccion.equals("Aportes")?"Registrar aporte":"Solicitar crédito",Tema.AZUL));
                        if(esAdmin() && seccion.equals("Créditos")){
                            campos.add(boton("Aprobar solicitud",Tema.VERDE)); campos.add(boton("Rechazar solicitud",Tema.ROJO));
                        }
                    }
                    if(seccion.equals("Pagos")) campos.add(boton("Registrar siguiente cuota",Tema.VERDE));
                }
                form.add(campos,BorderLayout.NORTH); columnas.add(form,BorderLayout.WEST);
                JPanel derecha=tarjeta();
                if(!esSocio()) derecha.add(buscador(),BorderLayout.NORTH);
                derecha.add(detalle,BorderLayout.CENTER); columnas.add(derecha);
                pagina.add(columnas); actualizarDetalle();
            }
        }catch(IOException e){alerta(e.getMessage());}
        pagina.revalidate(); pagina.repaint();
    }
    private void campo(JPanel p,String texto,JTextField entrada){p.add(new JLabel(texto));p.add(entrada);}
    private JPanel buscador() throws IOException {
        JPanel p=new JPanel(new BorderLayout(6,6));p.setOpaque(false);
        JPanel barra=new JPanel(new BorderLayout(8,0));barra.setOpaque(false);
        barra.add(new JLabel("Cédula, apellido o nombre"),BorderLayout.WEST);
        barra.add(consulta);barra.add(boton("Buscar",Tema.AZUL),BorderLayout.EAST);p.add(barra,BorderLayout.NORTH);
        consulta.setActionCommand("Buscar");
        if(consulta.getActionListeners().length==0) consulta.addActionListener(this);
        JTable socios=tabla(new String[]{"Cédula / usuario","Apellidos y nombres"},control.buscarSocios(consulta.getText()));
        socios.getSelectionModel().addListSelectionListener(e->{
            int fila=socios.getSelectedRow();
            if(e.getValueIsAdjusting() || fila<0)return;
            id=socios.getValueAt(fila,0).toString(); persona=socios.getValueAt(fila,1).toString();
            try{actualizarDetalle();}catch(IOException error){alerta(error.getMessage());}
        });
        JScrollPane lista=new JScrollPane(socios);
        lista.setPreferredSize(new Dimension(320,seccion.equals("Socios")?305:135)); p.add(lista);
        return p;
    }
    private void actualizarDetalle() throws IOException {
        detalle.removeAll();detalle.setOpaque(false);
        seleccionado.setText(id.isEmpty()?"Selecciona una fila de la tabla":persona+" · "+id);
        if(!id.isEmpty()){
            detalle.add(Tema.crearSubtitulo(persona+"  ·  Ahorro USD "+control.ahorro(id)+"  ·  "+control.estado(id)),BorderLayout.NORTH);
            if(seccion.equals("Estado de cuenta")){
                JTabbedPane tabs=new JTabbedPane();
                tabs.addTab("Aportes",new JScrollPane(tabla(columnasAportes,control.movimientos(id,true))));
                tabs.addTab("Créditos",new JScrollPane(tabla(columnasCreditos,control.resumenCreditos(id))));
                tabs.addTab("Cuotas del último crédito",new JScrollPane(tabla(columnasCuotas,control.cuotas(id))));
                detalle.add(tabs);
            }else if(seccion.equals("Créditos")) detalle.add(new JScrollPane(tabla(columnasCreditos,control.resumenCreditos(id))));
            else if(seccion.equals("Pagos")) detalle.add(new JScrollPane(tabla(columnasCuotas,control.cuotas(id))));
            else if(seccion.equals("Aportes")) detalle.add(new JScrollPane(tabla(columnasAportes,control.movimientos(id,true))));
        }
        detalle.revalidate(); detalle.repaint();
    }
    private void inicio() throws IOException {
        if(esSocio()){
            JPanel p=tarjeta(); p.add(Tema.crearTitulo("Mi ahorro · USD "+control.ahorro(id)),BorderLayout.NORTH);
            p.add(new JScrollPane(tabla(columnasCreditos,control.resumenCreditos(id)))); pagina.add(p);return;
        }
        List<String[]> socios=control.buscarSocios("");
        List<String[]> pendientes=new ArrayList<>();
        List<String[]> saldos=new ArrayList<>();
        BigDecimal total=BigDecimal.ZERO;
        int vigentes=0,mora=0;
        for(String[] socio:socios){
            String codigo=socio[0];BigDecimal ahorro=control.ahorro(codigo);
            total=total.add(ahorro);saldos.add(new String[]{socio[1],ahorro.toString()});
            String estado=control.estado(codigo);
            if(estado.equals("Vigente")){
                vigentes++;for(String[] cuota:control.cuotas(codigo)) if(cuota[6].equals("En mora")) mora++;
            }else if(estado.equals("Pendiente")){
                List<String[]> filas=control.resumenCreditos(codigo);
                String[] fila=filas.get(filas.size()-1);
                pendientes.add(new String[]{socio[1],fila[2],fila[3]});
            }
        }
        JPanel cuerpo=new JPanel(new BorderLayout(12,18));cuerpo.setOpaque(false);
        JPanel tarjetas=new JPanel(new GridLayout(1,4,10,0));tarjetas.setOpaque(false);
        String[] titulos={"Socios registrados","Total aportado","Créditos vigentes","Cuotas en mora"};
        String[] valores={""+socios.size(),"USD "+total,""+vigentes,""+mora};
        for(int i=0;i<titulos.length;i++){
            JPanel t=tarjeta();t.add(new JLabel(titulos[i]),BorderLayout.NORTH);t.add(Tema.crearTitulo(valores[i]));tarjetas.add(t);
        }
        cuerpo.add(tarjetas,BorderLayout.NORTH);
        JPanel resumen=new JPanel(new GridLayout(1,2,12,0));resumen.setOpaque(false);
        JPanel grafico=tarjeta();grafico.add(new JLabel("Aportes acumulados por socio"),BorderLayout.NORTH);
        JPanel barras=new JPanel(new GridLayout(0,1,4,8));barras.setBackground(Color.WHITE);
        saldos.sort((a,b)->new BigDecimal(b[1]).compareTo(new BigDecimal(a[1])));
        for(int i=0;i<Math.min(6,saldos.size());i++){
            String[] saldo=saldos.get(i);JProgressBar barra=new JProgressBar(0,100);
            double mayor=Double.parseDouble(saldos.get(0)[1]);
            if(mayor>0) barra.setValue((int)Math.round(100*Double.parseDouble(saldo[1])/mayor));
            barra.setStringPainted(true);barra.setString(saldo[0]+" · USD "+saldo[1]);barras.add(barra);
        }
        JPanel zona=new JPanel(new BorderLayout());zona.setBackground(Color.WHITE);zona.add(barras,BorderLayout.NORTH);
        grafico.add(zona);resumen.add(grafico);
        JPanel prestamos=tarjeta();prestamos.add(new JLabel("Solicitudes pendientes"),BorderLayout.NORTH);
        prestamos.add(new JScrollPane(tabla(new String[]{"Socio","USD","Meses"},pendientes)));resumen.add(prestamos);
        cuerpo.add(resumen);pagina.add(cuerpo);
    }
    private void alerta(String texto){JOptionPane.showMessageDialog(this,texto,"CrediSocio",JOptionPane.INFORMATION_MESSAGE);}
    @Override public void actionPerformed(ActionEvent evento){
        String accion=evento.getActionCommand();
        try{
            if(accion.equals("Cerrar sesión")){control.cerrarSesion();new LoginView(control).setVisible(true);SwingUtilities.getWindowAncestor(this).dispose();return;}
            if(evento.getSource()==consulta || accion.equals("Buscar")){
                id="";persona="";mostrar();return;
            }
            if(((JButton)evento.getSource()).getParent()==menu){
                seccion=accion;monto.setText("");mostrar();return;
            }
            if(accion.equals("Registrar socio")){
                if(nombre.getText().isBlank() || apellidos.getText().isBlank())throw new IllegalArgumentException("Completa los nombres y apellidos.");
                control.registrarSocio(cedula.getText(),apellidos.getText().trim()+" "+nombre.getText().trim(),new String(clave.getPassword()));
                id=cedula.getText().trim();persona=apellidos.getText().trim()+" "+nombre.getText().trim();
                cedula.setText("");nombre.setText("");apellidos.setText("");clave.setText("");consulta.setText("");
            }else{
                if(id.isEmpty())throw new IllegalArgumentException("Selecciona al socio en la tabla.");
                switch(accion){
                    case "Registrar aporte":control.registrarAporte(id,monto.getText().trim());break;
                    case "Solicitar crédito":control.solicitar(id,monto.getText().trim(),plazo.getText().trim());break;
                    case "Aprobar solicitud":control.decidir(id,true);break;
                    case "Rechazar solicitud":control.decidir(id,false);break;
                    case "Registrar siguiente cuota":control.pagar(id);break;
                    default:return;
                }
            }
            monto.setText("");mostrar();alerta("Operación registrada.");
        }catch(IllegalArgumentException | IOException e){alerta(e.getMessage());}
    }
}
