package com.adwiiseagent.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class EventTicketTransactionStatisticsDTO implements Serializable {

    private Long eventId;
    private int totalTicketsSold;
    /** Number of purchase transactions (orders), not ticket quantity. */
    private int totalPurchases;
    private BigDecimal totalAmount;
    private BigDecimal netAmount;
    private Map<String, Integer> ticketsByStatus;
    private Map<String, BigDecimal> amountByStatus;

    // Task 11: Date range support
    private LocalDate startDate;
    private LocalDate endDate;

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public int getTotalTicketsSold() {
        return totalTicketsSold;
    }

    public void setTotalTicketsSold(int totalTicketsSold) {
        this.totalTicketsSold = totalTicketsSold;
    }

    public int getTotalPurchases() {
        return totalPurchases;
    }

    public void setTotalPurchases(int totalPurchases) {
        this.totalPurchases = totalPurchases;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public Map<String, Integer> getTicketsByStatus() {
        return ticketsByStatus;
    }

    public void setTicketsByStatus(Map<String, Integer> ticketsByStatus) {
        this.ticketsByStatus = ticketsByStatus;
    }

    public Map<String, BigDecimal> getAmountByStatus() {
        return amountByStatus;
    }

    public void setAmountByStatus(Map<String, BigDecimal> amountByStatus) {
        this.amountByStatus = amountByStatus;
    }

    // Task 11: Date range getters and setters
    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
