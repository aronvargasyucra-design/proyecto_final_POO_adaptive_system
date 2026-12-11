/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.tuuniversidad.plugin.api;


import com.tuuniversidad.domain.Documento;

public interface DocumentProcessor {
    String id();
    boolean supports(Documento doc);
    String process(Documento doc);
}