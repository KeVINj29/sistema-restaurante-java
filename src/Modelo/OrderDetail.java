package Modelo;

import java.math.BigDecimal;

public class OrderDetail {
    private int id;
    private int productsId;
    private BigDecimal prices;
    private int quantity;
    private BigDecimal subtotal;
    private int tableId;
    private int roomId; // Nuevo atributo para el ID de la sala

    // Constructor, getters y setters
    public OrderDetail() {
        this.prices = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
        this.quantity = 1;
    }

    // Getters y setters para todos los atributos, incluyendo tableId y roomId
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductsId() {
        return productsId;
    }

    public void setProductsId(int productsId) {
        this.productsId = productsId;
    }

    public BigDecimal getPrices() {
        return prices;
    }

    public void setPrices(BigDecimal prices) {
        this.prices = prices;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }
}