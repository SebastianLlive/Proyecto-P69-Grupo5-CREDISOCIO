package controlador;

import modelo.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Controlador {
    private final Repositorio<Socio> socios = new Repositorio<Socio>("socios.txt");
    private final Repositorio<Aporte> aportes = new Repositorio<Aporte>("aportes.txt");
    private final Repositorio<SolicitudCredito> solicitudes = new Repositorio<SolicitudCredito>("solicitudes.txt");
    private static final java.util.regex.Pattern USUARIO =
            java.util.regex.Pattern.compile("[0-9]{10}");

    private final Repositorio<String> eventos = new Repositorio<>("operaciones.txt");

    public void prepararArchivos() throws IOException {
        eventos.prepararArchivo();
        socios.prepararArchivo();
        aportes.prepararArchivo();
        solicitudes.prepararArchivo();
    }
    private String usuario = "";
    private String rol = "";

    public String getRol() { return rol; }
    public String getUsuario() { return usuario; }
    public void cerrarSesion() { usuario = ""; rol = ""; }

    private String[] buscar(String id) throws IOException {
        for (String linea : socios.leerLineas()) {
            String[] datos = linea.split(";", -1);
            if (datos[0].equalsIgnoreCase(id)) return datos;
        }
        return null;
    }
    public void iniciarSesion(String id, String clave) throws IOException {
        cerrarSesion();
        id = id.trim();
        if (id.equals("admin") && clave.equals("admin123")) rol = "Administrador";
        else if (id.equals("tesorero") && clave.equals("tesoro123")) rol = "Tesorero";
        else {
            String[] socio = buscar(id);
            if (socio == null || !SeguridadUtil.verificar(clave,socio[2]))
                throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
            id = socio[0];
            rol = "Socio";
        }
        usuario = id;
    }
    private void exigir(String necesario) {
        if (!rol.equals(necesario)) throw new IllegalArgumentException("Acceso restringido.");
    }
    public void registrarSocio(String id,String nombre,String clave) throws IOException {
        exigir("Administrador");
        id = id.trim();
        nombre = nombre.trim();
        if (!USUARIO.matcher(id).matches() || !nombre.matches("[\\p{L}][\\p{L} .'’-]{1,69}") || clave.length()<6)
            throw new IllegalArgumentException("Revise la cédula (10 dígitos), el nombre y la clave (mínimo 6 caracteres).");
        if (id.equalsIgnoreCase("admin") || id.equalsIgnoreCase("tesorero") || buscar(id)!=null)
            throw new IllegalArgumentException("Ese usuario ya existe.");
        socios.guardar(new Socio(id,nombre,SeguridadUtil.crearHash(clave)));
    }
    private BigDecimal monto(String texto) {
        if (!texto.matches("[0-9]{1,8}([.,][0-9]{1,2})?"))
            throw new IllegalArgumentException("Ingrese un monto con hasta dos decimales.");
        BigDecimal valor = new BigDecimal(texto.replace(',','.')).setScale(2);
        if (valor.signum()<=0) throw new IllegalArgumentException("El monto debe ser positivo.");
        return valor;
    }
    public void registrarAporte(String id,String valor) throws IOException {
        if (!rol.equals("Administrador")) exigir("Tesorero");
        String[] socio = buscar(id.trim());
        if (socio==null) throw new IllegalArgumentException("Socio desconocido.");
        aportes.guardar(new Aporte(socio[0],LocalDate.now().toString(),monto(valor).toPlainString()));
    }
    public BigDecimal ahorro(String id) throws IOException {
        verificarConsulta(id);
        BigDecimal total = new BigDecimal("0.00");
        for (String linea : aportes.leerLineas()) {
            String[] datos = linea.split(";");
            if (id.equals(datos[0])) total = total.add(new BigDecimal(datos[2]));
        }
        return total;
    }
    public void solicitar(String id,String valor,String meses) throws IOException {
        if (!rol.equals("Administrador")) exigir("Socio");
        verificarConsulta(id);
        if (buscar(id)==null) throw new IllegalArgumentException("Socio desconocido.");
        BigDecimal capital = monto(valor);
        if (capital.compareTo(ahorro(id).multiply(BigDecimal.valueOf(3)))>0)
            throw new IllegalArgumentException("El máximo es tres veces el ahorro.");
        if (!meses.matches("[0-9]{1,2}") || Integer.parseInt(meses)<3 || Integer.parseInt(meses)>24)
            throw new IllegalArgumentException("El plazo debe ser de 3 a 24 meses.");
        if (!estado(id).equals("Sin crédito") && !estado(id).equals("Pagado") && !estado(id).equals("Rechazado"))
            throw new IllegalArgumentException("Ya tiene una solicitud o crédito abierto.");
        solicitudes.guardar(new SolicitudCredito(id,LocalDate.now().toString(),capital.toPlainString(),meses,"Pendiente"));
    }
    private void verificarConsulta(String id) {
        if (rol.equals("Administrador") || rol.equals("Tesorero")) return;
        exigir("Socio");
        if (!usuario.equals(id)) throw new IllegalArgumentException("Solo puede consultar su cuenta.");
    }
    public List<String[]> buscarSocios(String texto) throws IOException {
        if (!rol.equals("Administrador")) exigir("Tesorero");
        List<String[]> resultado = new ArrayList<>();
        String[] palabras = normalizar(texto.trim()).split("\\s+");
        for (String linea : socios.leerLineas()) {
            String[] socio = linea.split(";");
            String datos = normalizar(socio[0]+" "+socio[1]);
            boolean coincide = true;
            for (String palabra : palabras) {
                if (!datos.contains(palabra)) coincide = false;
            }
            if (coincide) resultado.add(new String[]{socio[0],socio[1]});
        }
        return resultado;
    }
    private String normalizar(String texto) {
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(java.util.Locale.ROOT);
    }
    public List<String[]> movimientos(String id,boolean verAportes) throws IOException {
        verificarConsulta(id);
        List<String[]> filas = new ArrayList<>();
        List<String> lineas;
        if (verAportes) lineas = aportes.leerLineas();
        else lineas = solicitudes.leerLineas();
        for (String linea : lineas) {
            if (linea.startsWith(id+";")) filas.add(linea.split(";"));
        }
        return filas;
    }

    // El número de solicitud distingue los créditos sucesivos de un mismo socio.
    private List<String[]> historial(String id) throws IOException {
        return movimientos(id,false);
    }
    private List<String[]> eventosActuales(String id) throws IOException {
        int numero = historial(id).size();
        List<String[]> resultado = new ArrayList<>();
        for (String linea : eventos.leerLineas()) {
            String[] fila = linea.split(";");
            if (fila[0].equals(id) && fila[1].equals(String.valueOf(numero))) resultado.add(fila);
        }
        return resultado;
    }
    public String estado(String id) throws IOException {
        List<String[]> creditos = historial(id);
        if (creditos.isEmpty()) return "Sin crédito";
        List<String[]> eventos = eventosActuales(id);
        if (eventos.isEmpty()) return "Pendiente";
        if (eventos.get(0)[2].equals("Rechazado")) return "Rechazado";
        int plazo = Integer.parseInt(creditos.get(creditos.size()-1)[3]);
        return eventos.size()-1 == plazo ? "Pagado" : "Vigente";
    }
    public void decidir(String id,boolean aprobar) throws IOException {
        exigir("Administrador");
        if (!estado(id).equals("Pendiente")) throw new IllegalArgumentException("Seleccione una solicitud pendiente.");
        eventos.guardar(id+";"+historial(id).size()+";"+(aprobar?"Aprobado":"Rechazado")+";"+LocalDate.now());
    }
    public List<String[]> cuotas(String id) throws IOException {
        List<String[]> filas = new ArrayList<>();
        List<String[]> creditos = historial(id);
        List<String[]> realizados = eventosActuales(id);
        if (realizados.isEmpty() || realizados.get(0)[2].equals("Rechazado")) return filas;
        String[] credito = creditos.get(creditos.size()-1);
        int plazo = Integer.parseInt(credito[3]);
        BigDecimal saldo = new BigDecimal(credito[2]);
        BigDecimal tasa = new BigDecimal("0.01");
        BigDecimal factor = BigDecimal.ONE.add(tasa).pow(plazo);
        BigDecimal cuota = saldo.multiply(tasa).multiply(factor).divide(factor.subtract(BigDecimal.ONE),2,java.math.RoundingMode.HALF_UP);
        LocalDate inicio = LocalDate.parse(realizados.get(0)[3]);
        for (int i=1;i<=plazo;i++) {
            BigDecimal interes = saldo.multiply(tasa).setScale(2,java.math.RoundingMode.HALF_UP);
            BigDecimal capital = i==plazo ? saldo : cuota.subtract(interes).min(saldo);
            saldo=saldo.subtract(capital);
            LocalDate vence = inicio.plusMonths(i);
            String estado = i<realizados.size() ? "Pagada" : vence.isBefore(LocalDate.now()) ? "En mora" : "Pendiente";
            filas.add(new String[]{String.valueOf(i),vence.toString(),capital.add(interes).toString(),interes.toString(),capital.toString(),saldo.toString(),estado});
        }
        return filas;
    }
    public void pagar(String id) throws IOException {
        if (!rol.equals("Administrador")) exigir("Tesorero");
        if (!estado(id).equals("Vigente")) throw new IllegalArgumentException("Seleccione un crédito vigente.");
        eventos.guardar(id+";"+historial(id).size()+";Pago;"+LocalDate.now());
    }
    public List<String[]> resumenCreditos(String id) throws IOException {
        List<String[]> filas = historial(id);
        List<String> registros = eventos.leerLineas();
        for (int i=0;i<filas.size();i++) {
            String[] fila=filas.get(i);
            int pagos=0;
            for (String linea : registros) {
                String[] dato=linea.split(";");
                if (dato[0].equals(id) && dato[1].equals(String.valueOf(i+1))) {
                    if (dato[2].equals("Pago")) pagos++;
                    else fila[4]=dato[2].equals("Aprobado")?"Vigente":"Rechazado";
                }
            }
            if(pagos==Integer.parseInt(fila[3])) fila[4]="Pagado";
        }
        return filas;
    }
}
