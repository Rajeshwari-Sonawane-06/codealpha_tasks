package com.codealpha.stock.model;
import com.codealpha.stock.core.Sector;
public record NewsEvent(String headline, Sector targetSector, double impact) {}