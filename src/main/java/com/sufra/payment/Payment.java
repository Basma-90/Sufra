package com.sufra.payment;

public sealed interface Payment permits CashOnDelivery, Card, Wallet{
    
}