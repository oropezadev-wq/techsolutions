package pe.idat.techsolutions.modelo;

import pe.idat.techsolutions.inventario.ObservadorStock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Patrón Observer: el producto es el sujeto que avisa cuando su stock baja del mínimo
public class Producto {
    private final String codigo;
    private final String nombre;
    private final String categoria;
    private final BigDecimal precioBase;
    private int stock;
    private int stockMinimo;
    private final List<ObservadorStock> observadores = new ArrayList<>();

    public Producto(String codigo, String nombre, String categoria, BigDecimal precioBase, int stock, int stockMinimo) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El producto necesita código y nombre");
        }
        if (precioBase == null || precioBase.signum() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }
        if (stock < 0 || stockMinimo < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioBase = precioBase;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }

    public void agregarObservador(ObservadorStock observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void quitarObservador(ObservadorStock observador) {
        observadores.remove(observador);
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        if (cantidad > stock) {
            throw new IllegalArgumentException("No hay stock suficiente de " + nombre + " (quedan " + stock + ")");
        }
        stock -= cantidad;
        if (isStockBajo()) {
            notificar();
        }
    }

    public void reponerStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        stock += cantidad;
    }

    public void setStockMinimo(int stockMinimo) {
        if (stockMinimo < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        this.stockMinimo = stockMinimo;
        if (isStockBajo()) {
            notificar();
        }
    }

    public boolean isStockBajo() {
        return stock < stockMinimo;
    }

    private void notificar() {
        for (ObservadorStock observador : observadores) {
            observador.stockBajo(this);
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public int getStock() {
        return stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }
}
