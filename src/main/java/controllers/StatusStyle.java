package controllers;

import entities.Order;

import java.util.Map;

// Hvilken CSS-klasse statusmærket får for hver ordrestatus. Bruges både på sælgerens og kundens sider
public class StatusStyle {

    public static final Map<String, String> CSS_CLASSES = Map.of(
            Order.NEW, "status-new",
            Order.OFFER_SENT, "status-offer",
            Order.PAID, "status-accepted",
            Order.REJECTED, "status-rejected");
}
