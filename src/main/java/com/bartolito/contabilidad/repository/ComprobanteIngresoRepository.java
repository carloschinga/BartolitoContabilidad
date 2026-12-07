package com.bartolito.contabilidad.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@Repository
public class ComprobanteIngresoRepository {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private JdbcTemplate sigoldJdbc;

    public List<Map<String, Object>> generarComprobanteIngreso(
            Map<String, Object> request
    ) throws Exception {


        // ============================================
        // FECHA
        // ============================================

        Date fechaSql =
                convertirFecha(request.get("FechaIngreso"));

        Date fechaLiqSql =
                convertirFecha(request.get("FechaLiquidacion"));

        // ============================================
        // FIX: usar java.sql.Date explícitamente.
        //
        // Antes se usaba "Date" (java.util.Date, por el
        // import de arriba), y el driver JDBC lo enviaba a
        // SQL Server como el tipo moderno "datetime2", que
        // no calza con el parámetro @FechaIngreso DATETIME
        // del procedimiento -> "Error al convertir el tipo
        // de datos datetime2 a datetime".
        //
        // java.sql.Date sí se mapea correctamente a DATETIME.
        // ============================================


        // ============================================
        // DEBUG
        // ============================================

        Object debug =
                request.get("Debug");


        if (debug == null) {

            debug = 0;

        }


        // ============================================
        // DATOS
        // ============================================

        Object empresaId =
                request.get("EmpresaId");


        Object ctaBancEmpId =
                request.get("CtaBancEmpId");


        Object monto =
                request.get("Monto");


        Object operacion =
                request.get("Operacion");


        Object glosa =
                request.get("Glosa");


        Object tipConCajId =
                request.get("TipConCajId");


        Object conCajId =
                request.get("ConCajId");


        Object usuario =
                request.get("Usuario");


        // ============================================
        // DEBUG CONSOLA
        // ============================================

        System.out.println(
                "===================================="
        );

        System.out.println(
                "GENERAR COMPROBANTE INGRESO"
        );

        System.out.println(
                "EmpresaId     : " +
                        empresaId
        );

        System.out.println(
                "CtaBancEmpId  : " +
                        ctaBancEmpId
        );

        System.out.println(
                "FechaIngreso  : " +
                        request.get("FechaIngreso")
        );

        System.out.println(
                "Monto         : " +
                        monto
        );

        System.out.println(
                "Operacion     : [" +
                        operacion +
                        "]"
        );

        System.out.println(
                "Glosa         : " +
                        glosa
        );

        System.out.println(
                "TipConCajId   : " +
                        tipConCajId
        );

        System.out.println(
                "ConCajId      : " +
                        conCajId
        );

        System.out.println(
                "Usuario       : " +
                        usuario
        );

        System.out.println(
                "Debug         : " +
                        debug
        );

        System.out.println(
                "===================================="
        );


        // ============================================
        // SQL
        // ============================================

        String sql =
                "EXEC sp_bart_ComprobanteIngreso_Generar " +

                        "@EmpresaId=?," +

                        "@CtaBancEmpId=?," +

                        "@FechaLiquidacion=?," +

                        "@FechaIngreso=?," +

                        "@Monto=?," +

                        "@Operacion=?," +

                        "@Glosa=?," +

                        "@TipConCajId=?," +

                        "@ConCajId=?," +

                        "@Usuario=?," +

                        "@Debug=?";


        // ============================================
        // EJECUTAR SP
        // ============================================

        return sigoldJdbc.queryForList(

                sql,

                empresaId,

                ctaBancEmpId,

                fechaLiqSql,

                fechaSql,

                monto,

                operacion,

                glosa,

                tipConCajId,

                conCajId,

                usuario,

                debug

        );

    }


    private Date convertirFecha(Object valor) {

        if (valor == null || valor.toString().trim().isEmpty()) {
            return null;
        }

        String fecha = valor.toString().trim();

        LocalDate localDate;

        try {
            // Formato: yyyy-MM-dd
            localDate = LocalDate.parse(fecha);
        } catch (DateTimeParseException e) {
            // Formato: dd/MM/yyyy
            localDate = LocalDate.parse(
                    fecha,
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );
        }

        return java.sql.Date.valueOf(localDate);
    }

}