/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.sauces.appud10.controlador;

import es.sauces.appud10.modelo.Banco;
import es.sauces.appud10.modelo.Cuenta;
import es.sauces.appud10.modelo.CuentaDao;
import es.sauces.appud10.modelo.CuentaDaoCsv;
import es.sauces.appud10.modelo.DaoException;
import es.sauces.appud10.modelo.SaldoException;
import es.sauces.appud10.vista.Ventana;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 *
 * @author Ambrosio
 */
public class Controlador {
    private Ventana vista;
    private Banco modelo;

    public Controlador(Ventana vista, Banco modelo) {
        this.vista = vista;
        this.modelo = modelo;
    }
    
    public void buscarCuenta(){
        String codigo=vista.getCodigo();
        try {
            Cuenta cuenta=modelo.getCuenta(codigo);
            
            if(cuenta!=null){
                
                vista.mostrarTitular(cuenta.getTitular());
                vista.mostrarSaldo(cuenta.getSaldo());
                
            }else{
                
                vista.mostrarMensaje("NO EXISTE UNA CUENTA CON ESE CODIGO");
                vista.limpiarCampos();
                
            }
            
            
        } catch (DaoException ex) {
            Logger.getLogger(Controlador.class.getName()).log(Level.SEVERE, null, ex);
            vista.mostrarMensaje(ex.toString());
        }
    }
    
    
    public void abrirCuenta(){
        String codigo=vista.getCodigo();
        String titular=vista.getTitular();
        float saldo=vista.getSaldo();
        
        try {
            if(modelo.abrirCuenta(codigo, titular, saldo)){
                
                vista.mostrarMensaje("CUENTA CREADA CON EXITO");
                
            }else{
                
                vista.mostrarMensaje("NO SE HA PODIDO ABRIR LA CUENTA");
                
            }
        } catch (SaldoException | DaoException ex) {
            vista.mostrarMensaje(ex.getMessage());
        }
        
    }
    public void operarConCuenta(){
        
        try {
            String codigo=vista.getCodigo();
            Cuenta cuenta=modelo.getCuenta(codigo);
            String operacion;
            float cantidad;
            
            cantidad=vista.getCantidad();
        
        
        if(cuenta!=null){
            operacion=vista.getOperacion();
            
            switch(operacion){
                case "INGRESAR" ->{
                    cuenta.ingresar(cantidad);
                    modelo.modificarCuenta(cuenta);
                    vista.mostrarSaldo(cuenta.getSaldo());
                }
                
                case "REINTEGRAR" ->{
                    cuenta.reintegrar(cantidad);
                    modelo.modificarCuenta(cuenta);
                    vista.mostrarSaldo(cuenta.getSaldo());
                }
            }
        }else{
            vista.mostrarMensaje("LA CUENTA NO EXISTE");
        }
        
        } catch (DaoException | SaldoException ex) {
            vista.mostrarMensaje(ex.getMessage());
        }
        
        
        
        
    }
    public void cancelarCuenta(){
        String codigo = (String) JOptionPane.showInputDialog("Introduce cuenta con la que trabajar");

        try {
            if (modelo.cancelarCuenta(codigo)) {
                vista.mostrarCuentas(modelo.getCuentas());
                vista.limpiarCampos();
                vista.mostrarMensaje("Cuenta cancelada");
            } else {
                vista.mostrarMensaje("La cuenta seleccionada no se ha podido cancelar");
            }
        } catch (DaoException ex) {
            vista.mostrarMensaje(ex.getMessage());
        }
    }
    public void listarCuentas(){
        try {
            vista.mostrarCuentas(modelo.getCuentas());
        } catch (DaoException ex) {
            vista.mostrarMensaje(ex.getMessage());
        }
    }
    public void importarCuentas(){}
    public void exportarCuentas(){}
    
    public void iniciar(){
        try {
            
            vista.mostrarCuentas(modelo.getCuentas());
            vista.mostrar();
            
        } catch (DaoException ex) {
            
            Logger.getLogger(Controlador.class.getName()).log(Level.SEVERE, null, ex);
            vista.mostrarMensaje(ex.toString());
            
        }
    }
    
    private CuentaDao getDao(String archivo){
        CuentaDao dao=null;
        String extension;
        int pos=archivo.lastIndexOf(".");
        if(pos>0){
            extension=archivo.substring(pos);
            switch(extension){
                case ".csv" -> dao=new CuentaDaoCsv(archivo);
                
            }
        }
        return dao;
    }
    
    
}
