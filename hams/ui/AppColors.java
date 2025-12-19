package com.hams.ui;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JComponent;

//Professional color palette
public class AppColors {
 public static final Color PRIMARY = new Color(41, 128, 185);    // Blue
 public static final Color SECONDARY = new Color(52, 152, 219);  // Light Blue
 public static final Color ACCENT = new Color(46, 204, 113);     // Green
 public static final Color DANGER = new Color(231, 76, 60);      // Red
 public static final Color WARNING = new Color(241, 196, 15);    // Yellow
 public static final Color DARK = new Color(44, 62, 80);         // Dark Blue
 public static final Color LIGHT = new Color(236, 240, 241);     // Light Gray


//Apply consistent styling
public static void applyModernStyle(JComponent component) {
 component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
 component.setBackground(Color.WHITE);
 component.setBorder(BorderFactory.createCompoundBorder(
     BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
     BorderFactory.createEmptyBorder(8, 10, 8, 10)
 ));}}

