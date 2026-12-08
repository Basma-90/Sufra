package com.sufra;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.Menu;
import com.sufra.menu.MenuItem;
import com.sufra.order.Checkout;
import com.sufra.order.Order;
import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.PromoEngine;

public class SufraApp {

    public static void main(String[] args) {
        Menu menu = new Menu();
        menu.add(new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN));
        menu.add(new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN));
        menu.add(new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN));
        menu.add(new MenuItem("FTR-S", "Sweet feteer", 11_000, Category.DESSERT));
        menu.add(new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT));
        menu.add(new MenuItem("SLD-T", "Tahini salad", 2_500, Category.SIDE));
        menu.add(new MenuItem("SOB-1", "Sobia", 3_000, Category.DRINK));
        menu.add(new MenuItem("ASB-1", "Sugarcane juice", 2_500, Category.DRINK));

        Checkout checkout = new Checkout(new DeliveryFeeCalculator(), new PromoEngine());

        System.out.println("Sufra - tonight's orders");
        System.out.println("Menu has " + menu.size() + " items");

        Order aya = new Order("SF-1001", new Phone("01012345678"));
        aya.addLine(menu.find("KSH-L"), 2);
        aya.addLine(menu.find("SOB-1"), 2);
        System.out.println(aya.getId() + " " + aya.getCustomer() + " 6 km, no promo   -> " + checkout.price(aya, 6, null));

        Order omar = new Order("SF-1002", new Phone("01198765432"));
        omar.addLine(menu.find("MLK-R"), 2);
        omar.addLine(menu.find("OMA-1"), 2);
        omar.addLine(menu.find("ASB-1"), 2);
        System.out.println(omar.getId() + " " + omar.getCustomer() + " 2 km, SUFRA20  -> " + checkout.price(omar, 2, "SUFRA20"));

        Order mona = new Order("SF-1003", new Phone("01234567890"));
        mona.addLine(menu.find("MLK-R"), 1);
        mona.addLine(menu.find("HAW-1"), 1);
        mona.addLine(menu.find("OMA-1"), 1);
        mona.addLine(menu.find("SLD-T"), 1);
        System.out.println(mona.getId() + " " + mona.getCustomer() + " 9 km, no promo   -> " + checkout.price(mona, 9, ""));

        mona.startPreparing();
        mona.dispatch();
        System.out.println(mona.getId() + " is " + mona.getStatus());
    }
}
