package Modelo;

import java.math.BigDecimal;

public class Pedido {
    private int id;
    private int status; // Referencia a la tabla proyecto_status
    private int orderDetailsId; // Parece redundante, la relación es a través de la tabla order_details
    private int tableId; // Referencia a la tabla proyecto_tables
    private int cashId; // Referencia a la tabla proyecto_cash
    private int cashRegisterId; // Referencia a la tabla proyecto_cash_register
    private int waiterId; // Referencia a la tabla proyecto_waiters
    private BigDecimal total;

    // Constructor, getters y setters para todos los atributos
    public Pedido() {
        this.total = BigDecimal.ZERO; // Inicializar total en cero
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getOrderDetailsId() {
        return orderDetailsId;
    }

    public void setOrderDetailsId(int orderDetailsId) {
        this.orderDetailsId = orderDetailsId;
    }

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public int getCashId() {
        return cashId;
    }

    public void setCashId(int cashId) {
        this.cashId = cashId;
    }

    public int getCashRegisterId() {
        return cashRegisterId;
    }

    public void setCashRegisterId(int cashRegisterId) {
        this.cashRegisterId = cashRegisterId;
    }

    public int getWaiterId() {
        return waiterId;
    }

    public void setWaiterId(int waiterId) {
        this.waiterId = waiterId;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}