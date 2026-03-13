package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.model.ViaturaChecklist;
import com.demo.MVPGCM.modules.mariapenha.model.*;
import com.demo.MVPGCM.modules.rondaescolar.model.*;
import com.demo.MVPGCM.model.StatusItem;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class RelatorioService {

    private static final Logger log = LoggerFactory.getLogger(RelatorioService.class);

    @Autowired
    private TalaoService talaoService;

    @Autowired
    private AbastecimentoService abastecimentoService;

    @Autowired
    private ManutencaoService manutencaoService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public byte[] gerarExcel(List<Talao> taloes) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Talões");

            // Estilo do título
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            // Estilo do cabeçalho
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Estilo das células de dados
            CellStyle dataStyle = workbook.createCellStyle();
            Font dataFont = workbook.createFont();
            dataFont.setFontHeightInPoints((short) 10);
            dataStyle.setFont(dataFont);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Estilo para números
            CellStyle numberStyle = workbook.createCellStyle();
            numberStyle.cloneStyleFrom(dataStyle);
            numberStyle.setAlignment(HorizontalAlignment.CENTER);

            // Estilo alternado (zebra)
            CellStyle dataStyleAlt = workbook.createCellStyle();
            dataStyleAlt.cloneStyleFrom(dataStyle);
            dataStyleAlt.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            dataStyleAlt.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Título
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE TALÕES - CONTROL GCM JALES");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 11));

            // Data do relatório
            Row dateRow = sheet.createRow(1);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total de registros: " + taloes.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 11));

            // Linha em branco
            sheet.createRow(2);

            // Cabeçalho
            Row headerRow = sheet.createRow(3);
            headerRow.setHeightInPoints(25);
            String[] colunas = {"Número", "Data Abertura", "Natureza", "Local", "Viatura", "GCM", "Operador", "Status", "Data Fechamento", "KM Inicial", "KM Final", "KM Rodados"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
            int rowNum = 4;
            int totalKm = 0;
            for (Talao talao : taloes) {
                Row row = sheet.createRow(rowNum);
                row.setHeightInPoints(20);
                CellStyle style = (rowNum % 2 == 0) ? dataStyle : dataStyleAlt;

                Cell c0 = row.createCell(0);
                c0.setCellValue(talao.getNumero());
                c0.setCellStyle(style);

                Cell c1 = row.createCell(1);
                c1.setCellValue(talao.getDataHoraAbertura().format(FORMATTER));
                c1.setCellStyle(style);

                Cell c2 = row.createCell(2);
                c2.setCellValue(talao.getNatureza().getDescricao());
                c2.setCellStyle(style);

                Cell c3 = row.createCell(3);
                c3.setCellValue(talao.getLocal());
                c3.setCellStyle(style);

                Cell c4 = row.createCell(4);
                c4.setCellValue(talao.getViatura().getPrefixo());
                c4.setCellStyle(style);

                Cell c5 = row.createCell(5);
                c5.setCellValue(talao.getGcmSolicitante().getNome());
                c5.setCellStyle(style);

                Cell c6 = row.createCell(6);
                c6.setCellValue(talao.getOperador().getNome());
                c6.setCellStyle(style);

                Cell c7 = row.createCell(7);
                c7.setCellValue(talao.getStatus().name());
                c7.setCellStyle(style);

                Cell c8 = row.createCell(8);
                c8.setCellValue(talao.getDataHoraFechamento() != null ?
                        talao.getDataHoraFechamento().format(FORMATTER) : "-");
                c8.setCellStyle(style);

                Cell c9 = row.createCell(9);
                c9.setCellValue(talao.getKmInicial());
                c9.setCellStyle(numberStyle);

                Cell c10 = row.createCell(10);
                c10.setCellValue(talao.getKmFinal() != null ? talao.getKmFinal() : 0);
                c10.setCellStyle(numberStyle);

                int kmRodados = talao.getKmFinal() != null ? talao.getKmFinal() - talao.getKmInicial() : 0;
                totalKm += kmRodados;

                Cell c11 = row.createCell(11);
                c11.setCellValue(kmRodados);
                c11.setCellStyle(numberStyle);

                rowNum++;
            }

            // Linha de total
            Row totalRow = sheet.createRow(rowNum + 1);
            totalRow.setHeightInPoints(25);
            Cell totalLabel = totalRow.createCell(10);
            totalLabel.setCellValue("TOTAL KM:");
            totalLabel.setCellStyle(headerStyle);
            Cell totalValue = totalRow.createCell(11);
            totalValue.setCellValue(totalKm);
            totalValue.setCellStyle(headerStyle);

            // Ajustar largura das colunas manualmente para melhor visualização
            sheet.setColumnWidth(0, 4000);  // Número
            sheet.setColumnWidth(1, 5000);  // Data Abertura
            sheet.setColumnWidth(2, 7000);  // Natureza
            sheet.setColumnWidth(3, 10000); // Local
            sheet.setColumnWidth(4, 3500);  // Viatura
            sheet.setColumnWidth(5, 5000);  // GCM
            sheet.setColumnWidth(6, 5000);  // Operador
            sheet.setColumnWidth(7, 3500);  // Status
            sheet.setColumnWidth(8, 5000);  // Data Fechamento
            sheet.setColumnWidth(9, 3500);  // KM Inicial
            sheet.setColumnWidth(10, 3500); // KM Final
            sheet.setColumnWidth(11, 4000); // KM Rodados

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] gerarExcelManutencoes(List<Manutencao> manutencoes) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Manutenções");

            // Estilo do título
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            // Estilo do cabeçalho
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.VIOLET.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Estilo das células de dados
            CellStyle dataStyle = workbook.createCellStyle();
            Font dataFont = workbook.createFont();
            dataFont.setFontHeightInPoints((short) 10);
            dataStyle.setFont(dataFont);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Estilo para moeda
            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.cloneStyleFrom(dataStyle);
            currencyStyle.setAlignment(HorizontalAlignment.RIGHT);
            DataFormat format = workbook.createDataFormat();
            currencyStyle.setDataFormat(format.getFormat("R$ #,##0.00"));

            // Estilo alternado
            CellStyle dataStyleAlt = workbook.createCellStyle();
            dataStyleAlt.cloneStyleFrom(dataStyle);
            dataStyleAlt.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            dataStyleAlt.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Título
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE MANUTENÇÕES - CONTROL GCM JALES");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            // Data do relatório
            Row dateRow = sheet.createRow(1);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total de registros: " + manutencoes.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 7));

            // Linha em branco
            sheet.createRow(2);

            // Cabeçalho
            Row headerRow = sheet.createRow(3);
            headerRow.setHeightInPoints(25);
            String[] colunas = {"Data", "Viatura", "Placa", "Tipo", "Descrição", "Custo", "KM", "Status"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
            int rowNum = 4;
            double totalCusto = 0;
            for (Manutencao m : manutencoes) {
                Row row = sheet.createRow(rowNum);
                row.setHeightInPoints(20);
                CellStyle style = (rowNum % 2 == 0) ? dataStyle : dataStyleAlt;

                Cell c0 = row.createCell(0);
                c0.setCellValue(m.getData().format(DATE_FORMATTER));
                c0.setCellStyle(style);

                Cell c1 = row.createCell(1);
                c1.setCellValue(m.getViatura().getPrefixo());
                c1.setCellStyle(style);

                Cell c2 = row.createCell(2);
                c2.setCellValue(m.getViatura().getPlaca());
                c2.setCellStyle(style);

                Cell c3 = row.createCell(3);
                c3.setCellValue(m.getTipo());
                c3.setCellStyle(style);

                Cell c4 = row.createCell(4);
                c4.setCellValue(m.getDescricao() != null ? m.getDescricao() : "-");
                c4.setCellStyle(style);

                Cell c5 = row.createCell(5);
                if (m.getCusto() != null) {
                    c5.setCellValue(m.getCusto().doubleValue());
                    totalCusto += m.getCusto().doubleValue();
                } else {
                    c5.setCellValue(0);
                }
                c5.setCellStyle(currencyStyle);

                Cell c6 = row.createCell(6);
                c6.setCellValue(m.getKmAtual() != null ? m.getKmAtual() + " km" : "-");
                c6.setCellStyle(style);

                Cell c7 = row.createCell(7);
                c7.setCellValue(m.getConcluida() ? "Concluída" : "Pendente");
                c7.setCellStyle(style);

                rowNum++;
            }

            // Linha de total
            Row totalRow = sheet.createRow(rowNum + 1);
            totalRow.setHeightInPoints(25);
            Cell totalLabel = totalRow.createCell(4);
            totalLabel.setCellValue("TOTAL GASTO:");
            totalLabel.setCellStyle(headerStyle);
            Cell totalValue = totalRow.createCell(5);
            totalValue.setCellValue(totalCusto);
            totalValue.setCellStyle(currencyStyle);

            // Ajustar largura das colunas
            sheet.setColumnWidth(0, 4000);  // Data
            sheet.setColumnWidth(1, 3500);  // Viatura
            sheet.setColumnWidth(2, 4000);  // Placa
            sheet.setColumnWidth(3, 5000);  // Tipo
            sheet.setColumnWidth(4, 12000); // Descrição
            sheet.setColumnWidth(5, 4500);  // Custo
            sheet.setColumnWidth(6, 4000);  // KM
            sheet.setColumnWidth(7, 4000);  // Status

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // Cores institucionais
    private static final java.awt.Color COR_PRIMARIA = new java.awt.Color(10, 22, 40);      // #0A1628
    private static final java.awt.Color COR_SECUNDARIA = new java.awt.Color(27, 42, 74);    // #1B2A4A
    private static final java.awt.Color COR_CINZA_CLARO = new java.awt.Color(248, 249, 251); // #F8F9FB
    private static final java.awt.Color COR_CINZA_TEXTO = new java.awt.Color(92, 102, 120);  // #5C6678
    private static final java.awt.Color COR_VERDE = new java.awt.Color(21, 128, 61);         // #15803D
    private static final java.awt.Color COR_VERMELHO = new java.awt.Color(185, 28, 28);      // #B91C1C
    private static final java.awt.Color COR_AMARELO = new java.awt.Color(202, 138, 4);       // #CA8A04

    public byte[] gerarPdf(List<Talao> taloes) throws DocumentException, IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 40, 40);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        // === CABEÇALHO INSTITUCIONAL ===
        addCabecalhoInstitucional(document, "RELATÓRIO DE TALÕES DE OCORRÊNCIA");

        // === KPIs ===
        long fechados = taloes.stream().filter(t -> t.getStatus().name().equals("FECHADO")).count();
        long abertos = taloes.size() - fechados;
        int kmTotal = taloes.stream()
            .filter(t -> t.getKmFinal() != null && t.getKmInicial() != null)
            .mapToInt(t -> t.getKmFinal() - t.getKmInicial())
            .sum();

        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(80);
        kpiTable.setSpacingBefore(15);
        kpiTable.setSpacingAfter(20);
        kpiTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        addKpiCellInst(kpiTable, "Total", String.valueOf(taloes.size()), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Fechados", String.valueOf(fechados), COR_VERDE);
        addKpiCellInst(kpiTable, "Abertos", String.valueOf(abertos), COR_VERMELHO);
        addKpiCellInst(kpiTable, "KM Rodados", kmTotal + " km", COR_SECUNDARIA);
        document.add(kpiTable);

        // === TABELA DE DADOS ===
        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.2f, 1.5f, 2.5f, 3f, 1f, 2f, 1.5f, 1f});

        String[] colunas = {"Número", "Data/Hora", "Natureza", "Local", "Viatura", "GCM", "Operador", "Status"};
        for (String coluna : colunas) {
            addHeaderCellInst(table, coluna);
        }

        boolean alt = false;
        for (Talao talao : taloes) {
            java.awt.Color bgColor = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;

            addDataCellInst(table, talao.getNumero(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, talao.getDataHoraAbertura().format(FORMATTER), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, abreviar(talao.getNatureza().getDescricao(), 28), bgColor, Element.ALIGN_LEFT);
            addDataCellInst(table, abreviar(talao.getLocal(), 32), bgColor, Element.ALIGN_LEFT);
            addDataCellInst(table, talao.getViatura().getPrefixo(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, abreviar(talao.getGcmSolicitante().getNome(), 18), bgColor, Element.ALIGN_LEFT);
            addDataCellInst(table, abreviar(talao.getOperador().getNome(), 15), bgColor, Element.ALIGN_LEFT);

            // Status com cor
            String status = talao.getStatus().name();
            java.awt.Color statusColor = status.equals("FECHADO") ? COR_VERDE : COR_VERMELHO;
            addDataCellInstColor(table, status, bgColor, statusColor);

            alt = !alt;
        }
        document.add(table);

        // === RODAPÉ ===
        addRodapeRelatorio(document);

        document.close();
        return outputStream.toByteArray();
    }

    public byte[] gerarPdfManutencoes(List<Manutencao> manutencoes) throws DocumentException, IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 40, 40);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        // === CABEÇALHO INSTITUCIONAL ===
        addCabecalhoInstitucional(document, "RELATÓRIO DE MANUTENÇÕES DA FROTA");

        // === KPIs ===
        long concluidas = manutencoes.stream().filter(Manutencao::getConcluida).count();
        long pendentes = manutencoes.size() - concluidas;
        BigDecimal totalCusto = manutencoes.stream()
            .filter(m -> m.getCusto() != null)
            .map(Manutencao::getCusto)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(80);
        kpiTable.setSpacingBefore(15);
        kpiTable.setSpacingAfter(20);
        kpiTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        addKpiCellInst(kpiTable, "Total", String.valueOf(manutencoes.size()), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Concluídas", String.valueOf(concluidas), COR_VERDE);
        addKpiCellInst(kpiTable, "Pendentes", String.valueOf(pendentes), COR_VERMELHO);
        addKpiCellInst(kpiTable, "Custo Total", String.format("R$ %.2f", totalCusto), COR_SECUNDARIA);
        document.add(kpiTable);

        // === TABELA DE DADOS ===
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.2f, 1f, 1.8f, 4f, 1.3f, 1f, 1.2f});

        String[] colunas = {"Data", "Viatura", "Tipo", "Descrição", "Custo", "KM", "Status"};
        for (String coluna : colunas) {
            addHeaderCellInst(table, coluna);
        }

        boolean alt = false;
        for (Manutencao m : manutencoes) {
            java.awt.Color bgColor = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;

            addDataCellInst(table, m.getData().format(DATE_FORMATTER), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, m.getViatura().getPrefixo(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, abreviar(m.getTipo(), 20), bgColor, Element.ALIGN_LEFT);
            addDataCellInst(table, m.getDescricao() != null ? abreviar(m.getDescricao(), 45) : "-", bgColor, Element.ALIGN_LEFT);
            addDataCellInst(table, m.getCusto() != null ? String.format("R$ %.2f", m.getCusto()) : "-", bgColor, Element.ALIGN_RIGHT);
            addDataCellInst(table, m.getKmAtual() != null ? m.getKmAtual().toString() : "-", bgColor, Element.ALIGN_CENTER);

            String status = m.getConcluida() ? "Concluída" : "Pendente";
            java.awt.Color statusColor = m.getConcluida() ? COR_VERDE : COR_VERMELHO;
            addDataCellInstColor(table, status, bgColor, statusColor);

            alt = !alt;
        }
        document.add(table);

        // === RODAPÉ ===
        addRodapeRelatorio(document);

        document.close();
        return outputStream.toByteArray();
    }

    private void addCell(PdfPTable table, String text, com.lowagie.text.Font font, java.awt.Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(5);
        table.addCell(cell);
    }

    private String abreviar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() > max ? texto.substring(0, max) + "..." : texto;
    }

    public byte[] gerarPdfDiario(LocalDate data) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 30, 30, 40, 40);
            PdfWriter.getInstance(document, outputStream);
            document.open();

            String dataFormatada = data.format(DATE_FORMATTER);
            String[] diasSemana = {"", "Segunda-feira", "Terça-feira", "Quarta-feira",
                                   "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"};
            String diaSemana = diasSemana[data.getDayOfWeek().getValue()];

            // === CABEÇALHO INSTITUCIONAL ===
            addCabecalhoDiario(document, dataFormatada, diaSemana);

            // Estatísticas
            Map<String, Object> stats = talaoService.getEstatisticasDia(data);
            long total = (Long) stats.get("total");
            long abertos = (Long) stats.get("abertos");
            long fechados = (Long) stats.get("fechados");
            long kmRodados = (Long) stats.get("kmRodados");

            // === KPIs ===
            PdfPTable kpiTable = new PdfPTable(4);
            kpiTable.setWidthPercentage(90);
            kpiTable.setSpacingBefore(15);
            kpiTable.setSpacingAfter(20);
            kpiTable.setHorizontalAlignment(Element.ALIGN_CENTER);

            addKpiCellInst(kpiTable, "Total Talões", String.valueOf(total), COR_SECUNDARIA);
            addKpiCellInst(kpiTable, "Fechados", String.valueOf(fechados), COR_VERDE);
            addKpiCellInst(kpiTable, "Abertos", String.valueOf(abertos), COR_VERMELHO);
            addKpiCellInst(kpiTable, "KM Rodados", kmRodados + " km", COR_SECUNDARIA);
            document.add(kpiTable);

            // === RESUMO POR NATUREZA ===
            @SuppressWarnings("unchecked")
            Map<String, Long> naturezas = (Map<String, Long>) stats.get("porNatureza");
            if (!naturezas.isEmpty()) {
                addSecaoTitulo(document, "Distribuição por Natureza");

                PdfPTable tableNat = new PdfPTable(2);
                tableNat.setWidthPercentage(60);
                tableNat.setWidths(new float[]{4f, 1f});
                tableNat.setHorizontalAlignment(Element.ALIGN_LEFT);
                tableNat.setSpacingAfter(15);

                addHeaderCellInst(tableNat, "Natureza");
                addHeaderCellInst(tableNat, "Qtd");

                boolean alt = false;
                for (Map.Entry<String, Long> entry : naturezas.entrySet()) {
                    java.awt.Color bg = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;
                    addDataCellInst(tableNat, entry.getKey(), bg, Element.ALIGN_LEFT);
                    addDataCellInst(tableNat, String.valueOf(entry.getValue()), bg, Element.ALIGN_CENTER);
                    alt = !alt;
                }
                document.add(tableNat);
            }

            // === LISTA DE TALÕES ===
            @SuppressWarnings("unchecked")
            List<Talao> taloes = (List<Talao>) stats.get("taloes");
            if (!taloes.isEmpty()) {
                addSecaoTitulo(document, "Talões do Dia");

                PdfPTable tableTaloes = new PdfPTable(7);
                tableTaloes.setWidthPercentage(100);
                tableTaloes.setWidths(new float[]{1.2f, 0.8f, 2.2f, 2.5f, 1f, 1.8f, 1f});

                String[] cols = {"Número", "Hora", "Natureza", "Local", "Viatura", "GCM", "Status"};
                for (String col : cols) {
                    addHeaderCellInst(tableTaloes, col);
                }

                boolean alt = false;
                for (Talao talao : taloes) {
                    java.awt.Color bg = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;
                    addDataCellInst(tableTaloes, talao.getNumero(), bg, Element.ALIGN_CENTER);
                    addDataCellInst(tableTaloes, talao.getDataHoraAbertura().format(TIME_FORMATTER), bg, Element.ALIGN_CENTER);
                    addDataCellInst(tableTaloes, abreviar(talao.getNatureza().getDescricao(), 25), bg, Element.ALIGN_LEFT);
                    addDataCellInst(tableTaloes, abreviar(talao.getLocal(), 28), bg, Element.ALIGN_LEFT);
                    addDataCellInst(tableTaloes, talao.getViatura().getPrefixo(), bg, Element.ALIGN_CENTER);
                    addDataCellInst(tableTaloes, abreviar(talao.getGcmSolicitante().getNome(), 18), bg, Element.ALIGN_LEFT);

                    String status = talao.getStatus().name();
                    java.awt.Color statusColor = status.equals("FECHADO") ? COR_VERDE : COR_VERMELHO;
                    addDataCellInstColor(tableTaloes, status, bg, statusColor);
                    alt = !alt;
                }
                document.add(tableTaloes);
            }

            // === RODAPÉ ===
            addRodapeRelatorio(document);

            document.close();
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF diário: " + e.getMessage(), e);
        }
    }

    private void addCabecalhoDiario(Document document, String dataFormatada, String diaSemana) throws DocumentException {
        // Barra superior
        PdfPTable headerBar = new PdfPTable(1);
        headerBar.setWidthPercentage(100);
        PdfPCell barCell = new PdfPCell();
        barCell.setBackgroundColor(COR_PRIMARIA);
        barCell.setFixedHeight(8);
        barCell.setBorder(Rectangle.NO_BORDER);
        headerBar.addCell(barCell);
        document.add(headerBar);

        // Instituição
        Paragraph inst = new Paragraph("GUARDA CIVIL MUNICIPAL DE JALES",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_PRIMARIA));
        inst.setAlignment(Element.ALIGN_CENTER);
        inst.setSpacingBefore(15);
        document.add(inst);

        // Sistema
        Paragraph sistema = new Paragraph("Sistema de Controle Operacional",
            FontFactory.getFont(FontFactory.HELVETICA, 10, COR_CINZA_TEXTO));
        sistema.setAlignment(Element.ALIGN_CENTER);
        sistema.setSpacingAfter(10);
        document.add(sistema);

        // Título
        Paragraph titulo = new Paragraph("RELATÓRIO OPERACIONAL DIÁRIO",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COR_SECUNDARIA));
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(titulo);

        // Data
        Paragraph dataP = new Paragraph(dataFormatada + " - " + diaSemana,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, COR_PRIMARIA));
        dataP.setAlignment(Element.ALIGN_CENTER);
        dataP.setSpacingAfter(3);
        document.add(dataP);

        // Período
        Paragraph periodo = new Paragraph("Período: 00:00 às 23:59",
            FontFactory.getFont(FontFactory.HELVETICA, 9, COR_CINZA_TEXTO));
        periodo.setAlignment(Element.ALIGN_CENTER);
        document.add(periodo);
    }

    private void addSecaoTitulo(Document document, String titulo) throws DocumentException {
        Paragraph p = new Paragraph(titulo,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COR_SECUNDARIA));
        p.setSpacingBefore(15);
        p.setSpacingAfter(8);
        document.add(p);
    }

    private void addHeaderCell(PdfPTable table, String text) {
        addHeaderCellInst(table, text);
    }

    private void addDataCell(PdfPTable table, String text) {
        addDataCellInst(table, text, java.awt.Color.WHITE, Element.ALIGN_LEFT);
    }

    /**
     * Gera PDF do relatório diário com seções opcionais
     * @param data Data do relatório (00:00 às 23:59)
     * @param incluirTaloes Incluir seção de talões
     * @param incluirAbastecimentos Incluir seção de abastecimentos
     * @param incluirManutencoes Incluir seção de manutenções
     */
    public byte[] gerarPdfDiarioCompleto(LocalDate data, boolean incluirTaloes,
            boolean incluirAbastecimentos, boolean incluirManutencoes) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 30, 30, 40, 40);
            PdfWriter.getInstance(document, outputStream);

            document.open();

            String dataFormatada = data.format(DATE_FORMATTER);
            String[] diasSemana = {"", "Segunda-feira", "Terça-feira", "Quarta-feira",
                                   "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"};
            String diaSemana = diasSemana[data.getDayOfWeek().getValue()];

            // ===== CABEÇALHO INSTITUCIONAL =====
            addCabecalhoDiario(document, dataFormatada, diaSemana);

            // ===== SEÇÃO DE TALÕES =====
            if (incluirTaloes) {
                addSecaoTaloesInst(document, data);
            }

            // ===== SEÇÃO DE ABASTECIMENTOS =====
            if (incluirAbastecimentos) {
                addSecaoAbastecimentosInst(document, data);
            }

            // ===== SEÇÃO DE MANUTENÇÕES =====
            if (incluirManutencoes) {
                addSecaoManutencoesInst(document, data);
            }

            // ===== RODAPÉ =====
            addRodapeRelatorio(document);

            document.close();
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF: " + e.getMessage(), e);
        }
    }

    private void addLineDivider(Document document) throws DocumentException {
        Paragraph line = new Paragraph("─────────────────────────────────────────────────────────────────────────────────");
        line.getFont().setColor(java.awt.Color.LIGHT_GRAY);
        line.setSpacingBefore(10);
        line.setSpacingAfter(10);
        document.add(line);
    }

    // ========== SEÇÕES INSTITUCIONAIS PARA RELATÓRIO DIÁRIO COMPLETO ==========

    private void addSecaoTaloesInst(Document document, LocalDate data) throws DocumentException {
        // Título da seção
        addSecaoTituloInst(document, "TALÕES DE ATENDIMENTO", new java.awt.Color(59, 130, 246)); // blue

        // Estatísticas
        Map<String, Object> stats = talaoService.getEstatisticasDia(data);
        long total = (Long) stats.get("total");
        long abertos = (Long) stats.get("abertos");
        long fechados = (Long) stats.get("fechados");
        long kmRodados = (Long) stats.get("kmRodados");

        @SuppressWarnings("unchecked")
        Map<String, Object> tempoMedio = (Map<String, Object>) stats.get("tempoMedio");
        String tempoMedioStr = (String) tempoMedio.get("formatado");

        @SuppressWarnings("unchecked")
        Map<String, Object> horaPico = (Map<String, Object>) stats.get("horaPico");
        String horaPicoStr = (String) horaPico.get("hora");

        // KPIs
        PdfPTable kpiTable = new PdfPTable(6);
        kpiTable.setWidthPercentage(100);
        kpiTable.setSpacingAfter(12);
        try {
            kpiTable.setWidths(new float[]{1f, 1f, 1f, 1f, 1f, 1f});
        } catch (Exception e) {
            log.debug("Erro ao definir larguras da tabela KPI: {}", e.getMessage());
        }

        addKpiCellInst(kpiTable, "Total", String.valueOf(total), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Fechados", String.valueOf(fechados), COR_VERDE);
        addKpiCellInst(kpiTable, "Abertos", String.valueOf(abertos), COR_VERMELHO);
        addKpiCellInst(kpiTable, "KM Rodados", kmRodados + " km", COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Tempo Médio", tempoMedioStr, new java.awt.Color(124, 58, 237));
        addKpiCellInst(kpiTable, "Hora Pico", horaPicoStr, new java.awt.Color(220, 38, 38));

        document.add(kpiTable);

        // Resumo por Natureza
        @SuppressWarnings("unchecked")
        Map<String, Long> naturezas = (Map<String, Long>) stats.get("porNatureza");
        if (!naturezas.isEmpty()) {
            Paragraph subTitulo = new Paragraph("Distribuição por Natureza",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, COR_SECUNDARIA));
            subTitulo.setSpacingBefore(8);
            subTitulo.setSpacingAfter(5);
            document.add(subTitulo);

            PdfPTable tableNat = new PdfPTable(2);
            tableNat.setWidthPercentage(50);
            try {
                tableNat.setWidths(new float[]{4f, 1f});
            } catch (Exception e) {
                log.debug("Erro ao definir larguras da tabela Naturezas: {}", e.getMessage());
            }
            tableNat.setHorizontalAlignment(Element.ALIGN_LEFT);
            tableNat.setSpacingAfter(10);

            addHeaderCellInst(tableNat, "Natureza");
            addHeaderCellInst(tableNat, "Qtd");

            boolean alt = false;
            for (Map.Entry<String, Long> entry : naturezas.entrySet()) {
                java.awt.Color bg = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;
                addDataCellInst(tableNat, entry.getKey(), bg, Element.ALIGN_LEFT);
                addDataCellInst(tableNat, String.valueOf(entry.getValue()), bg, Element.ALIGN_CENTER);
                alt = !alt;
            }
            document.add(tableNat);
        }

        // Lista de Talões
        @SuppressWarnings("unchecked")
        List<Talao> taloes = (List<Talao>) stats.get("taloes");
        if (!taloes.isEmpty()) {
            Paragraph subTitulo = new Paragraph("Lista de Talões",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, COR_SECUNDARIA));
            subTitulo.setSpacingBefore(5);
            subTitulo.setSpacingAfter(5);
            document.add(subTitulo);

            PdfPTable tableTaloes = new PdfPTable(7);
            tableTaloes.setWidthPercentage(100);
            try {
                tableTaloes.setWidths(new float[]{1.3f, 0.8f, 2.2f, 2.5f, 1f, 1.5f, 1f});
            } catch (Exception e) {
                log.debug("Erro ao definir larguras da tabela Taloes: {}", e.getMessage());
            }

            String[] cols = {"Número", "Hora", "Natureza", "Local", "Viatura", "GCM", "Status"};
            for (String col : cols) {
                addHeaderCellInst(tableTaloes, col);
            }

            boolean alt = false;
            for (Talao talao : taloes) {
                java.awt.Color bg = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;
                addDataCellInst(tableTaloes, talao.getNumero(), bg, Element.ALIGN_CENTER);
                addDataCellInst(tableTaloes, talao.getDataHoraAbertura().format(TIME_FORMATTER), bg, Element.ALIGN_CENTER);
                addDataCellInst(tableTaloes, abreviar(talao.getNatureza().getDescricao(), 25), bg, Element.ALIGN_LEFT);
                addDataCellInst(tableTaloes, abreviar(talao.getLocal(), 25), bg, Element.ALIGN_LEFT);
                addDataCellInst(tableTaloes, talao.getViatura().getPrefixo(), bg, Element.ALIGN_CENTER);
                addDataCellInst(tableTaloes, abreviar(talao.getGcmSolicitante().getNome(), 15), bg, Element.ALIGN_LEFT);

                String status = talao.getStatus().name();
                java.awt.Color statusColor = status.equals("FECHADO") ? COR_VERDE : COR_VERMELHO;
                addDataCellInstColor(tableTaloes, status, bg, statusColor);
                alt = !alt;
            }
            document.add(tableTaloes);
        }
    }

    private void addSecaoAbastecimentosInst(Document document, LocalDate data) throws DocumentException {
        // Título da seção
        addSecaoTituloInst(document, "ABASTECIMENTOS", COR_VERDE);

        // Dados
        Map<String, Object> stats = abastecimentoService.getEstatisticasDia(data);
        int total = (Integer) stats.get("total");
        BigDecimal totalGasto = (BigDecimal) stats.get("totalGasto");
        BigDecimal totalLitros = (BigDecimal) stats.get("totalLitros");

        // KPIs
        PdfPTable kpiTable = new PdfPTable(3);
        kpiTable.setWidthPercentage(60);
        kpiTable.setSpacingAfter(12);
        kpiTable.setHorizontalAlignment(Element.ALIGN_LEFT);

        addKpiCellInst(kpiTable, "Total", String.valueOf(total), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Litros", String.format("%.1f L", totalLitros), new java.awt.Color(21, 101, 192));
        addKpiCellInst(kpiTable, "Gasto", String.format("R$ %.2f", totalGasto), COR_VERMELHO);

        document.add(kpiTable);

        // Lista de Abastecimentos
        @SuppressWarnings("unchecked")
        List<Abastecimento> abastecimentos = (List<Abastecimento>) stats.get("abastecimentos");
        if (!abastecimentos.isEmpty()) {
            PdfPTable tableAbast = new PdfPTable(6);
            tableAbast.setWidthPercentage(100);
            try {
                tableAbast.setWidths(new float[]{1f, 1.5f, 1.5f, 1.5f, 2f, 1.5f});
            } catch (Exception e) {
                log.debug("Erro ao definir larguras da tabela Abastecimentos: {}", e.getMessage());
            }

            String[] cols = {"Hora", "Viatura", "Litros", "Valor", "Posto", "Responsável"};
            for (String col : cols) {
                addHeaderCellGreenInst(tableAbast, col);
            }

            boolean alt = false;
            for (Abastecimento a : abastecimentos) {
                java.awt.Color bg = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;
                addDataCellInst(tableAbast, a.getDataHora().format(TIME_FORMATTER), bg, Element.ALIGN_CENTER);
                addDataCellInst(tableAbast, a.getViatura().getPrefixo(), bg, Element.ALIGN_CENTER);
                addDataCellInst(tableAbast, String.format("%.1f L", a.getLitros()), bg, Element.ALIGN_RIGHT);
                addDataCellInst(tableAbast, String.format("R$ %.2f", a.getValorTotal()), bg, Element.ALIGN_RIGHT);
                addDataCellInst(tableAbast, a.getPosto() != null ? abreviar(a.getPosto(), 18) : "-", bg, Element.ALIGN_LEFT);
                addDataCellInst(tableAbast, a.getResponsavel() != null ? abreviar(a.getResponsavel().getNome(), 15) : "-", bg, Element.ALIGN_LEFT);
                alt = !alt;
            }
            document.add(tableAbast);
        } else {
            Paragraph vazio = new Paragraph("Nenhum abastecimento registrado neste dia.",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, COR_CINZA_TEXTO));
            vazio.setSpacingAfter(10);
            document.add(vazio);
        }
    }

    private void addSecaoManutencoesInst(Document document, LocalDate data) throws DocumentException {
        // Título da seção
        addSecaoTituloInst(document, "MANUTENÇÕES", new java.awt.Color(124, 58, 237)); // purple

        // Dados
        Map<String, Object> stats = manutencaoService.getEstatisticasDia(data);
        int total = (Integer) stats.get("total");
        long pendentes = (Long) stats.get("pendentes");
        long concluidas = (Long) stats.get("concluidas");
        BigDecimal totalGasto = (BigDecimal) stats.get("totalGasto");

        // KPIs
        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(70);
        kpiTable.setSpacingAfter(12);
        kpiTable.setHorizontalAlignment(Element.ALIGN_LEFT);

        addKpiCellInst(kpiTable, "Total", String.valueOf(total), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Concluídas", String.valueOf(concluidas), COR_VERDE);
        addKpiCellInst(kpiTable, "Pendentes", String.valueOf(pendentes), new java.awt.Color(234, 88, 12));
        addKpiCellInst(kpiTable, "Custo", String.format("R$ %.2f", totalGasto), COR_VERMELHO);

        document.add(kpiTable);

        // Lista de Manutenções
        @SuppressWarnings("unchecked")
        List<Manutencao> manutencoes = (List<Manutencao>) stats.get("manutencoes");
        if (!manutencoes.isEmpty()) {
            PdfPTable tableManut = new PdfPTable(5);
            tableManut.setWidthPercentage(100);
            try {
                tableManut.setWidths(new float[]{1.5f, 2f, 3f, 1.5f, 1.5f});
            } catch (Exception e) {
                log.debug("Erro ao definir larguras da tabela Manutencoes: {}", e.getMessage());
            }

            String[] cols = {"Viatura", "Tipo", "Descrição", "Custo", "Status"};
            for (String col : cols) {
                addHeaderCellPurpleInst(tableManut, col);
            }

            boolean alt = false;
            for (Manutencao m : manutencoes) {
                java.awt.Color bg = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;
                addDataCellInst(tableManut, m.getViatura().getPrefixo(), bg, Element.ALIGN_CENTER);
                addDataCellInst(tableManut, abreviar(m.getTipo(), 18), bg, Element.ALIGN_LEFT);
                addDataCellInst(tableManut, m.getDescricao() != null ? abreviar(m.getDescricao(), 35) : "-", bg, Element.ALIGN_LEFT);
                addDataCellInst(tableManut, m.getCusto() != null ? String.format("R$ %.2f", m.getCusto()) : "-", bg, Element.ALIGN_RIGHT);

                String status = m.getConcluida() ? "Concluída" : "Pendente";
                java.awt.Color statusColor = m.getConcluida() ? COR_VERDE : new java.awt.Color(234, 88, 12);
                addDataCellInstColor(tableManut, status, bg, statusColor);
                alt = !alt;
            }
            document.add(tableManut);
        } else {
            Paragraph vazio = new Paragraph("Nenhuma manutenção registrada neste dia.",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, COR_CINZA_TEXTO));
            vazio.setSpacingAfter(10);
            document.add(vazio);
        }
    }

    private void addSecaoTituloInst(Document document, String titulo, java.awt.Color cor) throws DocumentException {
        // Linha separadora antes do título
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        separator.setSpacingBefore(15);
        PdfPCell sepCell = new PdfPCell();
        sepCell.setBackgroundColor(new java.awt.Color(226, 229, 235));
        sepCell.setFixedHeight(1);
        sepCell.setBorder(Rectangle.NO_BORDER);
        separator.addCell(sepCell);
        document.add(separator);

        // Título com ícone visual
        PdfPTable titleTable = new PdfPTable(1);
        titleTable.setWidthPercentage(100);
        titleTable.setSpacingBefore(10);
        titleTable.setSpacingAfter(10);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setPaddingLeft(0);

        Paragraph p = new Paragraph(titulo,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, cor));
        titleCell.addElement(p);
        titleTable.addCell(titleCell);
        document.add(titleTable);
    }

    private void addHeaderCellGreenInst(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, java.awt.Color.WHITE)));
        cell.setBackgroundColor(COR_VERDE);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderColor(new java.awt.Color(16, 100, 48));
        table.addCell(cell);
    }

    private void addHeaderCellPurpleInst(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, java.awt.Color.WHITE)));
        cell.setBackgroundColor(new java.awt.Color(124, 58, 237));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderColor(new java.awt.Color(91, 33, 182));
        table.addCell(cell);
    }

    private void addSecaoTaloes(Document document, LocalDate data) throws DocumentException {
        // Título da seção
        com.lowagie.text.Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14,
            new java.awt.Color(26, 35, 126));
        Paragraph sectionTitle = new Paragraph("TALÕES DE ATENDIMENTO", sectionFont);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        // Estatísticas
        Map<String, Object> stats = talaoService.getEstatisticasDia(data);
        long total = (Long) stats.get("total");
        long abertos = (Long) stats.get("abertos");
        long fechados = (Long) stats.get("fechados");
        long kmRodados = (Long) stats.get("kmRodados");

        @SuppressWarnings("unchecked")
        Map<String, Object> tempoMedio = (Map<String, Object>) stats.get("tempoMedio");
        String tempoMedioStr = (String) tempoMedio.get("formatado");

        @SuppressWarnings("unchecked")
        Map<String, Object> horaPico = (Map<String, Object>) stats.get("horaPico");
        String horaPicoStr = (String) horaPico.get("hora");

        // Tabela de KPIs
        PdfPTable kpiTable = new PdfPTable(6);
        kpiTable.setWidthPercentage(100);
        kpiTable.setSpacingAfter(15);

        addKpiCell(kpiTable, "Total", String.valueOf(total), new java.awt.Color(26, 35, 126));
        addKpiCell(kpiTable, "Fechados", String.valueOf(fechados), new java.awt.Color(46, 125, 50));
        addKpiCell(kpiTable, "Abertos", String.valueOf(abertos), new java.awt.Color(245, 124, 0));
        addKpiCell(kpiTable, "KM Rodados", kmRodados + " km", new java.awt.Color(0, 105, 92));
        addKpiCell(kpiTable, "Tempo Médio", tempoMedioStr, new java.awt.Color(94, 53, 177));
        addKpiCell(kpiTable, "Hora Pico", horaPicoStr, new java.awt.Color(198, 40, 40));

        document.add(kpiTable);

        // Resumo por Natureza
        @SuppressWarnings("unchecked")
        Map<String, Long> naturezas = (Map<String, Long>) stats.get("porNatureza");
        if (!naturezas.isEmpty()) {
            document.add(new Paragraph("Por Natureza:",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
            document.add(new Paragraph(" "));

            PdfPTable tableNat = new PdfPTable(2);
            tableNat.setWidthPercentage(50);
            tableNat.setWidths(new float[]{3f, 1f});
            tableNat.setHorizontalAlignment(Element.ALIGN_LEFT);

            addHeaderCell(tableNat, "Natureza");
            addHeaderCell(tableNat, "Qtd");

            for (Map.Entry<String, Long> entry : naturezas.entrySet()) {
                addDataCell(tableNat, entry.getKey());
                addDataCell(tableNat, String.valueOf(entry.getValue()));
            }
            document.add(tableNat);
            document.add(new Paragraph(" "));
        }

        // Lista de Talões
        @SuppressWarnings("unchecked")
        List<Talao> taloes = (List<Talao>) stats.get("taloes");
        if (!taloes.isEmpty()) {
            document.add(new Paragraph("Lista de Talões:",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
            document.add(new Paragraph(" "));

            PdfPTable tableTaloes = new PdfPTable(7);
            tableTaloes.setWidthPercentage(100);
            tableTaloes.setWidths(new float[]{1.3f, 0.8f, 2.2f, 2.5f, 1f, 1.5f, 1f});

            addHeaderCell(tableTaloes, "Número");
            addHeaderCell(tableTaloes, "Hora");
            addHeaderCell(tableTaloes, "Natureza");
            addHeaderCell(tableTaloes, "Local");
            addHeaderCell(tableTaloes, "Viatura");
            addHeaderCell(tableTaloes, "GCM");
            addHeaderCell(tableTaloes, "Status");

            for (Talao talao : taloes) {
                addDataCell(tableTaloes, talao.getNumero());
                addDataCell(tableTaloes, talao.getDataHoraAbertura().format(TIME_FORMATTER));
                addDataCell(tableTaloes, abreviar(talao.getNatureza().getDescricao(), 25));
                addDataCell(tableTaloes, abreviar(talao.getLocal(), 25));
                addDataCell(tableTaloes, talao.getViatura().getPrefixo());
                addDataCell(tableTaloes, abreviar(talao.getGcmSolicitante().getNome(), 15));
                addDataCell(tableTaloes, talao.getStatus().name());
            }
            document.add(tableTaloes);
        }
    }

    private void addSecaoAbastecimentos(Document document, LocalDate data) throws DocumentException {
        // Título da seção
        com.lowagie.text.Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14,
            new java.awt.Color(0, 105, 92));
        Paragraph sectionTitle = new Paragraph("ABASTECIMENTOS", sectionFont);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        // Dados
        Map<String, Object> stats = abastecimentoService.getEstatisticasDia(data);
        int total = (Integer) stats.get("total");
        BigDecimal totalGasto = (BigDecimal) stats.get("totalGasto");
        BigDecimal totalLitros = (BigDecimal) stats.get("totalLitros");

        // KPIs
        PdfPTable kpiTable = new PdfPTable(3);
        kpiTable.setWidthPercentage(60);
        kpiTable.setSpacingAfter(15);
        kpiTable.setHorizontalAlignment(Element.ALIGN_LEFT);

        addKpiCell(kpiTable, "Total", String.valueOf(total), new java.awt.Color(0, 105, 92));
        addKpiCell(kpiTable, "Litros", String.format("%.1f L", totalLitros), new java.awt.Color(21, 101, 192));
        addKpiCell(kpiTable, "Gasto", String.format("R$ %.2f", totalGasto), new java.awt.Color(198, 40, 40));

        document.add(kpiTable);

        // Lista de Abastecimentos
        @SuppressWarnings("unchecked")
        List<Abastecimento> abastecimentos = (List<Abastecimento>) stats.get("abastecimentos");
        if (!abastecimentos.isEmpty()) {
            PdfPTable tableAbast = new PdfPTable(6);
            tableAbast.setWidthPercentage(100);
            tableAbast.setWidths(new float[]{1f, 1.5f, 1.5f, 1.5f, 2f, 1.5f});

            addHeaderCellGreen(tableAbast, "Hora");
            addHeaderCellGreen(tableAbast, "Viatura");
            addHeaderCellGreen(tableAbast, "Litros");
            addHeaderCellGreen(tableAbast, "Valor");
            addHeaderCellGreen(tableAbast, "Posto");
            addHeaderCellGreen(tableAbast, "Responsável");

            for (Abastecimento a : abastecimentos) {
                addDataCell(tableAbast, a.getDataHora().format(TIME_FORMATTER));
                addDataCell(tableAbast, a.getViatura().getPrefixo());
                addDataCell(tableAbast, String.format("%.1f L", a.getLitros()));
                addDataCell(tableAbast, String.format("R$ %.2f", a.getValorTotal()));
                addDataCell(tableAbast, a.getPosto() != null ? a.getPosto() : "-");
                addDataCell(tableAbast, a.getResponsavel() != null ?
                    abreviar(a.getResponsavel().getNome(), 15) : "-");
            }
            document.add(tableAbast);
        } else {
            document.add(new Paragraph("Nenhum abastecimento registrado neste dia.",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, java.awt.Color.GRAY)));
        }
    }

    private void addSecaoManutencoes(Document document, LocalDate data) throws DocumentException {
        // Título da seção
        com.lowagie.text.Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14,
            new java.awt.Color(123, 31, 162));
        Paragraph sectionTitle = new Paragraph("MANUTENÇÕES", sectionFont);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        // Dados
        Map<String, Object> stats = manutencaoService.getEstatisticasDia(data);
        int total = (Integer) stats.get("total");
        long pendentes = (Long) stats.get("pendentes");
        long concluidas = (Long) stats.get("concluidas");
        BigDecimal totalGasto = (BigDecimal) stats.get("totalGasto");

        // KPIs
        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(70);
        kpiTable.setSpacingAfter(15);
        kpiTable.setHorizontalAlignment(Element.ALIGN_LEFT);

        addKpiCell(kpiTable, "Total", String.valueOf(total), new java.awt.Color(123, 31, 162));
        addKpiCell(kpiTable, "Concluídas", String.valueOf(concluidas), new java.awt.Color(46, 125, 50));
        addKpiCell(kpiTable, "Pendentes", String.valueOf(pendentes), new java.awt.Color(245, 124, 0));
        addKpiCell(kpiTable, "Custo", String.format("R$ %.2f", totalGasto), new java.awt.Color(198, 40, 40));

        document.add(kpiTable);

        // Lista de Manutenções
        @SuppressWarnings("unchecked")
        List<Manutencao> manutencoes = (List<Manutencao>) stats.get("manutencoes");
        if (!manutencoes.isEmpty()) {
            PdfPTable tableManut = new PdfPTable(5);
            tableManut.setWidthPercentage(100);
            tableManut.setWidths(new float[]{1.5f, 2f, 3f, 1.5f, 1.5f});

            addHeaderCellPurple(tableManut, "Viatura");
            addHeaderCellPurple(tableManut, "Tipo");
            addHeaderCellPurple(tableManut, "Descrição");
            addHeaderCellPurple(tableManut, "Custo");
            addHeaderCellPurple(tableManut, "Status");

            for (Manutencao m : manutencoes) {
                addDataCell(tableManut, m.getViatura().getPrefixo());
                addDataCell(tableManut, m.getTipo());
                addDataCell(tableManut, m.getDescricao() != null ? abreviar(m.getDescricao(), 35) : "-");
                addDataCell(tableManut, m.getCusto() != null ?
                    String.format("R$ %.2f", m.getCusto()) : "-");
                addDataCell(tableManut, m.getConcluida() ? "Concluída" : "Pendente");
            }
            document.add(tableManut);
        } else {
            document.add(new Paragraph("Nenhuma manutenção registrada neste dia.",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, java.awt.Color.GRAY)));
        }
    }

    private void addKpiCell(PdfPTable table, String label, String value, java.awt.Color color) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.BOX);
        cell.setBorderColor(color);
        cell.setBorderWidth(1.5f);
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);

        Paragraph pValue = new Paragraph(value,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, color));
        pValue.setAlignment(Element.ALIGN_CENTER);

        Paragraph pLabel = new Paragraph(label,
            FontFactory.getFont(FontFactory.HELVETICA, 8, java.awt.Color.GRAY));
        pLabel.setAlignment(Element.ALIGN_CENTER);

        cell.addElement(pValue);
        cell.addElement(pLabel);
        table.addCell(cell);
    }

    private void addHeaderCellGreen(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
        cell.setBackgroundColor(new java.awt.Color(0, 105, 92));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addHeaderCellPurple(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
        cell.setBackgroundColor(new java.awt.Color(123, 31, 162));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    // ========== EXPORTAÇÃO DE ABASTECIMENTOS ==========

    public byte[] gerarExcelAbastecimentos(List<Abastecimento> abastecimentos) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Abastecimentos");

            // Estilos
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle numberStyle = workbook.createCellStyle();
            numberStyle.cloneStyleFrom(dataStyle);
            numberStyle.setAlignment(HorizontalAlignment.RIGHT);

            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_TEAL.getIndex());
            titleStyle.setFont(titleFont);

            // Título
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE ABASTECIMENTOS - CONTROL GCM JALES");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            // Data de geração
            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDateTime.now().format(FORMATTER));

            // Cabeçalho
            Row headerRow = sheet.createRow(3);
            String[] headers = {"Data/Hora", "Viatura", "Placa", "Litros", "Valor Total", "Preço/L", "KM", "Posto"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
            int rowNum = 4;
            BigDecimal totalLitros = BigDecimal.ZERO;
            BigDecimal totalValor = BigDecimal.ZERO;

            for (Abastecimento a : abastecimentos) {
                Row row = sheet.createRow(rowNum++);

                Cell c0 = row.createCell(0);
                c0.setCellValue(a.getDataHora().format(FORMATTER));
                c0.setCellStyle(dataStyle);

                Cell c1 = row.createCell(1);
                c1.setCellValue(a.getViatura().getPrefixo());
                c1.setCellStyle(dataStyle);

                Cell c2 = row.createCell(2);
                c2.setCellValue(a.getViatura().getPlaca());
                c2.setCellStyle(dataStyle);

                Cell c3 = row.createCell(3);
                c3.setCellValue(a.getLitros() != null ? a.getLitros().doubleValue() : 0);
                c3.setCellStyle(numberStyle);

                Cell c4 = row.createCell(4);
                c4.setCellValue(a.getValorTotal() != null ? a.getValorTotal().doubleValue() : 0);
                c4.setCellStyle(numberStyle);

                Cell c5 = row.createCell(5);
                c5.setCellValue(a.getPrecoLitro() != null ? a.getPrecoLitro().doubleValue() : 0);
                c5.setCellStyle(numberStyle);

                Cell c6 = row.createCell(6);
                c6.setCellValue(a.getKmAtual() != null ? a.getKmAtual() : 0);
                c6.setCellStyle(numberStyle);

                Cell c7 = row.createCell(7);
                c7.setCellValue(a.getPosto() != null ? a.getPosto() : "-");
                c7.setCellStyle(dataStyle);

                if (a.getLitros() != null) totalLitros = totalLitros.add(a.getLitros());
                if (a.getValorTotal() != null) totalValor = totalValor.add(a.getValorTotal());
            }

            // Totais
            rowNum++;
            Row totalRow = sheet.createRow(rowNum);
            Cell totalLabel = totalRow.createCell(2);
            totalLabel.setCellValue("TOTAIS:");
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            CellStyle boldStyle = workbook.createCellStyle();
            boldStyle.setFont(boldFont);
            totalLabel.setCellStyle(boldStyle);

            Cell totalLitrosCell = totalRow.createCell(3);
            totalLitrosCell.setCellValue(totalLitros.doubleValue());
            totalLitrosCell.setCellStyle(boldStyle);

            Cell totalValorCell = totalRow.createCell(4);
            totalValorCell.setCellValue(totalValor.doubleValue());
            totalValorCell.setCellStyle(boldStyle);

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfAbastecimentos(List<Abastecimento> abastecimentos) throws DocumentException, IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 40, 40);
        PdfWriter.getInstance(document, out);
        document.open();

        // === CABEÇALHO INSTITUCIONAL ===
        addCabecalhoInstitucional(document, "RELATÓRIO DE ABASTECIMENTOS");

        // === KPIs ===
        BigDecimal totalLitros = BigDecimal.ZERO;
        BigDecimal totalValor = BigDecimal.ZERO;
        for (Abastecimento a : abastecimentos) {
            if (a.getLitros() != null) totalLitros = totalLitros.add(a.getLitros());
            if (a.getValorTotal() != null) totalValor = totalValor.add(a.getValorTotal());
        }

        BigDecimal mediaPreco = BigDecimal.ZERO;
        if (totalLitros.compareTo(BigDecimal.ZERO) > 0) {
            mediaPreco = totalValor.divide(totalLitros, 3, java.math.RoundingMode.HALF_UP);
        }

        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(80);
        kpiTable.setSpacingBefore(15);
        kpiTable.setSpacingAfter(20);
        kpiTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        addKpiCellInst(kpiTable, "Registros", String.valueOf(abastecimentos.size()), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Total Litros", String.format("%.1f L", totalLitros), COR_VERDE);
        addKpiCellInst(kpiTable, "Total Gasto", String.format("R$ %.2f", totalValor), COR_VERMELHO);
        addKpiCellInst(kpiTable, "Média R$/L", String.format("R$ %.3f", mediaPreco), COR_SECUNDARIA);
        document.add(kpiTable);

        // === TABELA DE DADOS ===
        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 1f, 1.2f, 1f, 1.2f, 1f, 1f, 2f});

        String[] colunas = {"Data/Hora", "Viatura", "Placa", "Litros", "Valor", "R$/L", "KM", "Posto"};
        for (String coluna : colunas) {
            addHeaderCellInst(table, coluna);
        }

        boolean alt = false;
        for (Abastecimento a : abastecimentos) {
            java.awt.Color bgColor = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;

            addDataCellInst(table, a.getDataHora().format(FORMATTER), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, a.getViatura().getPrefixo(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, a.getViatura().getPlaca(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, a.getLitros() != null ? String.format("%.1f", a.getLitros()) : "-", bgColor, Element.ALIGN_RIGHT);
            addDataCellInst(table, a.getValorTotal() != null ? String.format("R$ %.2f", a.getValorTotal()) : "-", bgColor, Element.ALIGN_RIGHT);
            addDataCellInst(table, a.getPrecoLitro() != null ? String.format("%.3f", a.getPrecoLitro()) : "-", bgColor, Element.ALIGN_RIGHT);
            addDataCellInst(table, a.getKmAtual() != null ? String.valueOf(a.getKmAtual()) : "-", bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, a.getPosto() != null ? abreviar(a.getPosto(), 20) : "-", bgColor, Element.ALIGN_LEFT);

            alt = !alt;
        }
        document.add(table);

        // === RODAPÉ ===
        addRodapeRelatorio(document);

        document.close();
        return out.toByteArray();
    }

    // ========== EXPORTAÇÃO DE EFETIVO ==========

    public byte[] gerarExcelEfetivo(List<Gcm> gcms) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Efetivo");

            // Estilos
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyleAlt = workbook.createCellStyle();
            dataStyleAlt.cloneStyleFrom(dataStyle);
            dataStyleAlt.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            dataStyleAlt.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            titleStyle.setFont(titleFont);

            // Título
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE EFETIVO - GUARDA CIVIL MUNICIPAL DE JALES");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 11));

            // Data de geração
            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDateTime.now().format(FORMATTER) + " | Total de registros: " + gcms.size());

            // Cabeçalho
            Row headerRow = sheet.createRow(3);
            String[] headers = {"Matrícula", "Nome", "Posto", "Situação", "Lotação", "CNH", "Validade CNH",
                               "Porte Arma", "Validade Porte", "Telefone", "E-mail", "Admissão"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
            int rowNum = 4;
            for (Gcm gcm : gcms) {
                Row row = sheet.createRow(rowNum);
                CellStyle style = (rowNum % 2 == 0) ? dataStyle : dataStyleAlt;

                Cell c0 = row.createCell(0);
                c0.setCellValue(gcm.getMatricula());
                c0.setCellStyle(style);

                Cell c1 = row.createCell(1);
                c1.setCellValue(gcm.getNome());
                c1.setCellStyle(style);

                Cell c2 = row.createCell(2);
                c2.setCellValue(gcm.getPosto() != null ? gcm.getPosto().getDescricao() : "-");
                c2.setCellStyle(style);

                Cell c3 = row.createCell(3);
                c3.setCellValue(gcm.getSituacao() != null ? gcm.getSituacao().getDescricao() : "-");
                c3.setCellStyle(style);

                Cell c4 = row.createCell(4);
                c4.setCellValue(gcm.getLotacao() != null ? gcm.getLotacao() : "-");
                c4.setCellStyle(style);

                Cell c5 = row.createCell(5);
                c5.setCellValue(gcm.getCnhCategoria() != null ? gcm.getCnhCategoria() : "-");
                c5.setCellStyle(style);

                Cell c6 = row.createCell(6);
                c6.setCellValue(gcm.getCnhValidade() != null ? gcm.getCnhValidade().format(DATE_FORMATTER) : "-");
                c6.setCellStyle(style);

                Cell c7 = row.createCell(7);
                c7.setCellValue(gcm.getPossuiPorteArma() != null && gcm.getPossuiPorteArma() ? "Sim" : "Não");
                c7.setCellStyle(style);

                Cell c8 = row.createCell(8);
                c8.setCellValue(gcm.getValidadePorte() != null ? gcm.getValidadePorte().format(DATE_FORMATTER) : "-");
                c8.setCellStyle(style);

                Cell c9 = row.createCell(9);
                c9.setCellValue(gcm.getTelefone() != null ? gcm.getTelefone() : "-");
                c9.setCellStyle(style);

                Cell c10 = row.createCell(10);
                c10.setCellValue(gcm.getEmail() != null ? gcm.getEmail() : "-");
                c10.setCellStyle(style);

                Cell c11 = row.createCell(11);
                c11.setCellValue(gcm.getDataAdmissao() != null ? gcm.getDataAdmissao().format(DATE_FORMATTER) : "-");
                c11.setCellStyle(style);

                rowNum++;
            }

            // Ajustar largura das colunas
            sheet.setColumnWidth(0, 3500);  // Matrícula
            sheet.setColumnWidth(1, 8000);  // Nome
            sheet.setColumnWidth(2, 5000);  // Posto
            sheet.setColumnWidth(3, 4500);  // Situação
            sheet.setColumnWidth(4, 5000);  // Lotação
            sheet.setColumnWidth(5, 2500);  // CNH
            sheet.setColumnWidth(6, 4000);  // Validade CNH
            sheet.setColumnWidth(7, 3000);  // Porte Arma
            sheet.setColumnWidth(8, 4000);  // Validade Porte
            sheet.setColumnWidth(9, 4500);  // Telefone
            sheet.setColumnWidth(10, 7000); // E-mail
            sheet.setColumnWidth(11, 4000); // Admissão

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfEfetivo(List<Gcm> gcms) throws DocumentException, IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 40, 40);
        PdfWriter.getInstance(document, out);
        document.open();

        // === CABEÇALHO INSTITUCIONAL ===
        addCabecalhoInstitucional(document, "RELATÓRIO DO EFETIVO");

        // === KPIs ===
        long totalAtivos = gcms.stream().filter(g -> g.getAtivo() != null && g.getAtivo()).count();
        long disponiveis = gcms.stream().filter(g -> g.isDisponivel()).count();
        long comPorte = gcms.stream().filter(g -> g.getPossuiPorteArma() != null && g.getPossuiPorteArma()).count();
        long comAlertas = gcms.stream().filter(Gcm::temAlerta).count();

        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(80);
        kpiTable.setSpacingBefore(15);
        kpiTable.setSpacingAfter(20);
        kpiTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        addKpiCellInst(kpiTable, "Total", String.valueOf(gcms.size()), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Disponíveis", String.valueOf(disponiveis), COR_VERDE);
        addKpiCellInst(kpiTable, "Com Porte", String.valueOf(comPorte), new java.awt.Color(59, 130, 246));
        addKpiCellInst(kpiTable, "Com Alertas", String.valueOf(comAlertas), COR_VERMELHO);
        document.add(kpiTable);

        // === TABELA DE DADOS ===
        PdfPTable table = new PdfPTable(9);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f, 2.5f, 1.3f, 1.2f, 1.5f, 0.8f, 1.2f, 0.9f, 1.2f});

        String[] colunas = {"Matrícula", "Nome", "Posto", "Situação", "Lotação", "CNH", "Val. CNH", "Porte", "Val. Porte"};
        for (String coluna : colunas) {
            addHeaderCellInst(table, coluna);
        }

        boolean alt = false;
        for (Gcm gcm : gcms) {
            java.awt.Color bgColor = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;

            addDataCellInst(table, gcm.getMatricula(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, abreviar(gcm.getNome(), 25), bgColor, Element.ALIGN_LEFT);
            addDataCellInst(table, gcm.getPosto() != null ? gcm.getPosto().getAbreviacao() : "-", bgColor, Element.ALIGN_CENTER);

            // Situação com cor
            String situacao = gcm.getSituacao() != null ? gcm.getSituacao().getDescricao() : "-";
            java.awt.Color situacaoColor = gcm.isDisponivel() ? COR_VERDE : COR_VERMELHO;
            addDataCellInstColor(table, situacao, bgColor, situacaoColor);

            addDataCellInst(table, gcm.getLotacao() != null ? abreviar(gcm.getLotacao(), 15) : "-", bgColor, Element.ALIGN_LEFT);
            addDataCellInst(table, gcm.getCnhCategoria() != null ? gcm.getCnhCategoria() : "-", bgColor, Element.ALIGN_CENTER);

            // Validade CNH com alerta
            String cnhValidade = gcm.getCnhValidade() != null ? gcm.getCnhValidade().format(DATE_FORMATTER) : "-";
            java.awt.Color cnhColor = gcm.isCnhVencida() ? COR_VERMELHO :
                                       gcm.isCnhProximaVencer() ? new java.awt.Color(234, 88, 12) :
                                       new java.awt.Color(45, 52, 67);
            addDataCellInstColor(table, cnhValidade, bgColor, cnhColor);

            // Porte
            String porte = gcm.getPossuiPorteArma() != null && gcm.getPossuiPorteArma() ? "Sim" : "Não";
            java.awt.Color porteColor = gcm.getPossuiPorteArma() != null && gcm.getPossuiPorteArma() ? COR_VERDE : COR_CINZA_TEXTO;
            addDataCellInstColor(table, porte, bgColor, porteColor);

            // Validade Porte com alerta
            String porteValidade = gcm.getValidadePorte() != null ? gcm.getValidadePorte().format(DATE_FORMATTER) : "-";
            java.awt.Color porteValidadeColor = gcm.isPorteVencido() ? COR_VERMELHO :
                                                 gcm.isPorteProximoVencer() ? new java.awt.Color(234, 88, 12) :
                                                 new java.awt.Color(45, 52, 67);
            addDataCellInstColor(table, porteValidade, bgColor, porteValidadeColor);

            alt = !alt;
        }
        document.add(table);

        // === RODAPÉ ===
        addRodapeRelatorio(document);

        document.close();
        return out.toByteArray();
    }

    // ========== FICHA INDIVIDUAL DO AGENTE ==========

    public byte[] gerarExcelFichaAgente(Gcm gcm, List<Talao> taloes, Map<String, Object> estatisticas,
                                         boolean incluirDadosPessoais, boolean incluirTaloes, boolean incluirEstatisticas) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {

            // Estilos
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            titleStyle.setFont(titleFont);

            CellStyle sectionStyle = workbook.createCellStyle();
            Font sectionFont = workbook.createFont();
            sectionFont.setBold(true);
            sectionFont.setFontHeightInPoints((short) 12);
            sectionFont.setColor(IndexedColors.WHITE.getIndex());
            sectionStyle.setFont(sectionFont);
            sectionStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            sectionStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle labelStyle = workbook.createCellStyle();
            Font labelFont = workbook.createFont();
            labelFont.setBold(true);
            labelFont.setFontHeightInPoints((short) 10);
            labelStyle.setFont(labelFont);
            labelStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            labelStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // === ABA: DADOS DO AGENTE ===
            if (incluirDadosPessoais) {
                Sheet sheetDados = workbook.createSheet("Dados do Agente");
                int rowNum = 0;

                // Título
                Row titleRow = sheetDados.createRow(rowNum++);
                Cell titleCell = titleRow.createCell(0);
                titleCell.setCellValue("FICHA INDIVIDUAL - " + gcm.getNome().toUpperCase());
                titleCell.setCellStyle(titleStyle);
                sheetDados.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

                rowNum++; // linha em branco

                // Dados funcionais
                Row secRow1 = sheetDados.createRow(rowNum++);
                secRow1.createCell(0).setCellValue("DADOS FUNCIONAIS");
                secRow1.getCell(0).setCellStyle(sectionStyle);
                sheetDados.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 3));

                addDadoRow(sheetDados, rowNum++, "Matrícula:", gcm.getMatricula(), "Posto:", gcm.getPosto() != null ? gcm.getPosto().getDescricao() : "-", labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Situação:", gcm.getSituacao() != null ? gcm.getSituacao().getDescricao() : "-", "Lotação:", gcm.getLotacao() != null ? gcm.getLotacao() : "-", labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Data Admissão:", gcm.getDataAdmissao() != null ? gcm.getDataAdmissao().format(DATE_FORMATTER) : "-", "Tempo de Serviço:", gcm.getTempoServicoFormatado(), labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Status:", gcm.getAtivo() != null && gcm.getAtivo() ? "ATIVO" : "INATIVO", "", "", labelStyle, dataStyle);

                rowNum++; // linha em branco

                // Dados pessoais
                Row secRow2 = sheetDados.createRow(rowNum++);
                secRow2.createCell(0).setCellValue("DADOS PESSOAIS");
                secRow2.getCell(0).setCellStyle(sectionStyle);
                sheetDados.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 3));

                addDadoRow(sheetDados, rowNum++, "CPF:", gcm.getCpf() != null ? gcm.getCpf() : "-", "RG:", gcm.getRg() != null ? gcm.getRg() : "-", labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Nascimento:", gcm.getDataNascimento() != null ? gcm.getDataNascimento().format(DATE_FORMATTER) : "-", "Idade:", gcm.getIdade() != null ? gcm.getIdade() + " anos" : "-", labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Telefone:", gcm.getTelefone() != null ? gcm.getTelefone() : "-", "E-mail:", gcm.getEmail() != null ? gcm.getEmail() : "-", labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Tipo Sanguíneo:", gcm.getTipoSanguineo() != null ? gcm.getTipoSanguineo() : "-", "", "", labelStyle, dataStyle);

                rowNum++; // linha em branco

                // Documentação
                Row secRow3 = sheetDados.createRow(rowNum++);
                secRow3.createCell(0).setCellValue("DOCUMENTAÇÃO");
                secRow3.getCell(0).setCellStyle(sectionStyle);
                sheetDados.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 3));

                addDadoRow(sheetDados, rowNum++, "CNH Categoria:", gcm.getCnhCategoria() != null ? gcm.getCnhCategoria() : "-", "Validade CNH:", gcm.getCnhValidade() != null ? gcm.getCnhValidade().format(DATE_FORMATTER) + (gcm.isCnhVencida() ? " (VENCIDA)" : gcm.isCnhProximaVencer() ? " (VENCENDO)" : "") : "-", labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Porte de Arma:", gcm.getPossuiPorteArma() != null && gcm.getPossuiPorteArma() ? "SIM" : "NÃO", "Validade Porte:", gcm.getValidadePorte() != null ? gcm.getValidadePorte().format(DATE_FORMATTER) + (gcm.isPorteVencido() ? " (VENCIDO)" : gcm.isPorteProximoVencer() ? " (VENCENDO)" : "") : "-", labelStyle, dataStyle);
                addDadoRow(sheetDados, rowNum++, "Arma Modelo:", gcm.getArmaModelo() != null ? gcm.getArmaModelo() : "-", "Calibre:", gcm.getArmaCalibre() != null ? gcm.getArmaCalibre() : "-", labelStyle, dataStyle);

                // Alertas
                if (gcm.temAlerta()) {
                    rowNum++;
                    Row secRow4 = sheetDados.createRow(rowNum++);
                    secRow4.createCell(0).setCellValue("⚠️ ALERTAS PENDENTES");
                    secRow4.getCell(0).setCellStyle(sectionStyle);
                    sheetDados.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 3));

                    if (gcm.isCnhVencida() || gcm.isCnhProximaVencer()) {
                        Row r = sheetDados.createRow(rowNum++);
                        r.createCell(0).setCellValue("• CNH " + (gcm.isCnhVencida() ? "VENCIDA" : "próxima de vencer"));
                    }
                    if (gcm.isPorteVencido() || gcm.isPorteProximoVencer()) {
                        Row r = sheetDados.createRow(rowNum++);
                        r.createCell(0).setCellValue("• Porte de Arma " + (gcm.isPorteVencido() ? "VENCIDO" : "próximo de vencer"));
                    }
                    if (gcm.isAvaliacaoPsicologicaVencida() || gcm.isAvaliacaoPsicologicaProximaVencer()) {
                        Row r = sheetDados.createRow(rowNum++);
                        r.createCell(0).setCellValue("• Avaliação Psicológica " + (gcm.isAvaliacaoPsicologicaVencida() ? "VENCIDA" : "próxima de vencer"));
                    }
                    if (gcm.isTreinamentoTiroVencido() || gcm.isTreinamentoTiroProximoVencer()) {
                        Row r = sheetDados.createRow(rowNum++);
                        r.createCell(0).setCellValue("• Treinamento de Tiro " + (gcm.isTreinamentoTiroVencido() ? "VENCIDO" : "próximo de vencer"));
                    }
                }

                // Ajustar colunas
                sheetDados.setColumnWidth(0, 5000);
                sheetDados.setColumnWidth(1, 7000);
                sheetDados.setColumnWidth(2, 5000);
                sheetDados.setColumnWidth(3, 7000);
            }

            // === ABA: ESTATÍSTICAS ===
            if (incluirEstatisticas) {
                Sheet sheetStats = workbook.createSheet("Estatísticas");
                int rowNum = 0;

                Row titleRow = sheetStats.createRow(rowNum++);
                titleRow.createCell(0).setCellValue("ESTATÍSTICAS DE ATENDIMENTO - " + gcm.getNome());
                titleRow.getCell(0).setCellStyle(titleStyle);
                sheetStats.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

                rowNum++;

                Long total = (Long) estatisticas.getOrDefault("total", 0L);
                Long fechados = (Long) estatisticas.getOrDefault("fechados", 0L);
                Long abertos = (Long) estatisticas.getOrDefault("abertos", 0L);
                Long kmRodados = (Long) estatisticas.getOrDefault("kmRodados", 0L);

                addDadoRow(sheetStats, rowNum++, "Total de Talões:", String.valueOf(total), "Fechados:", String.valueOf(fechados), labelStyle, dataStyle);
                addDadoRow(sheetStats, rowNum++, "Em Aberto:", String.valueOf(abertos), "KM Rodados:", kmRodados + " km", labelStyle, dataStyle);

                rowNum++;

                // Naturezas mais atendidas
                @SuppressWarnings("unchecked")
                Map<String, Long> porNatureza = (Map<String, Long>) estatisticas.get("porNatureza");
                if (porNatureza != null && !porNatureza.isEmpty()) {
                    Row secRow = sheetStats.createRow(rowNum++);
                    secRow.createCell(0).setCellValue("NATUREZAS MAIS ATENDIDAS");
                    secRow.getCell(0).setCellStyle(sectionStyle);
                    sheetStats.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 1));

                    for (Map.Entry<String, Long> entry : porNatureza.entrySet()) {
                        Row r = sheetStats.createRow(rowNum++);
                        r.createCell(0).setCellValue(entry.getKey());
                        r.createCell(1).setCellValue(entry.getValue());
                    }
                }

                sheetStats.setColumnWidth(0, 10000);
                sheetStats.setColumnWidth(1, 5000);
                sheetStats.setColumnWidth(2, 5000);
                sheetStats.setColumnWidth(3, 5000);
            }

            // === ABA: HISTÓRICO DE TALÕES ===
            if (incluirTaloes && !taloes.isEmpty()) {
                Sheet sheetTaloes = workbook.createSheet("Histórico de Talões");
                int rowNum = 0;

                Row titleRow = sheetTaloes.createRow(rowNum++);
                titleRow.createCell(0).setCellValue("HISTÓRICO DE TALÕES - " + gcm.getNome() + " (" + taloes.size() + " registros)");
                titleRow.getCell(0).setCellStyle(titleStyle);
                sheetTaloes.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

                rowNum++;

                // Cabeçalho
                Row headerRow = sheetTaloes.createRow(rowNum++);
                String[] headers = {"Número", "Data/Hora", "Natureza", "Local", "Viatura", "Status", "Fechamento", "KM"};
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                }

                // Dados
                CellStyle dataStyleAlt = workbook.createCellStyle();
                dataStyleAlt.cloneStyleFrom(dataStyle);
                dataStyleAlt.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                dataStyleAlt.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                for (Talao talao : taloes) {
                    Row row = sheetTaloes.createRow(rowNum);
                    CellStyle style = (rowNum % 2 == 0) ? dataStyle : dataStyleAlt;

                    Cell c0 = row.createCell(0);
                    c0.setCellValue(talao.getNumero());
                    c0.setCellStyle(style);

                    Cell c1 = row.createCell(1);
                    c1.setCellValue(talao.getDataHoraAbertura().format(FORMATTER));
                    c1.setCellStyle(style);

                    Cell c2 = row.createCell(2);
                    c2.setCellValue(talao.getNatureza() != null ? talao.getNatureza().getDescricao() : "-");
                    c2.setCellStyle(style);

                    Cell c3 = row.createCell(3);
                    c3.setCellValue(talao.getLocal() != null ? talao.getLocal() : "-");
                    c3.setCellStyle(style);

                    Cell c4 = row.createCell(4);
                    c4.setCellValue(talao.getViatura() != null ? talao.getViatura().getPrefixo() : "-");
                    c4.setCellStyle(style);

                    Cell c5 = row.createCell(5);
                    c5.setCellValue(talao.getStatus().name());
                    c5.setCellStyle(style);

                    Cell c6 = row.createCell(6);
                    c6.setCellValue(talao.getDataHoraFechamento() != null ? talao.getDataHoraFechamento().format(FORMATTER) : "-");
                    c6.setCellStyle(style);

                    Cell c7 = row.createCell(7);
                    int km = talao.getKmFinal() != null && talao.getKmInicial() != null ? talao.getKmFinal() - talao.getKmInicial() : 0;
                    c7.setCellValue(km);
                    c7.setCellStyle(style);

                    rowNum++;
                }

                sheetTaloes.setColumnWidth(0, 3500);
                sheetTaloes.setColumnWidth(1, 5000);
                sheetTaloes.setColumnWidth(2, 8000);
                sheetTaloes.setColumnWidth(3, 10000);
                sheetTaloes.setColumnWidth(4, 3500);
                sheetTaloes.setColumnWidth(5, 3500);
                sheetTaloes.setColumnWidth(6, 5000);
                sheetTaloes.setColumnWidth(7, 3000);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void addDadoRow(Sheet sheet, int rowNum, String label1, String value1, String label2, String value2,
                            CellStyle labelStyle, CellStyle dataStyle) {
        Row row = sheet.createRow(rowNum);
        Cell c0 = row.createCell(0);
        c0.setCellValue(label1);
        c0.setCellStyle(labelStyle);

        Cell c1 = row.createCell(1);
        c1.setCellValue(value1);
        c1.setCellStyle(dataStyle);

        if (label2 != null && !label2.isEmpty()) {
            Cell c2 = row.createCell(2);
            c2.setCellValue(label2);
            c2.setCellStyle(labelStyle);

            Cell c3 = row.createCell(3);
            c3.setCellValue(value2);
            c3.setCellStyle(dataStyle);
        }
    }

    public byte[] gerarPdfFichaAgente(Gcm gcm, List<Talao> taloes, Map<String, Object> estatisticas,
                                       boolean incluirDadosPessoais, boolean incluirTaloes, boolean incluirEstatisticas) throws DocumentException, IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 30, 30, 40, 40);
        PdfWriter.getInstance(document, out);
        document.open();

        // === CABEÇALHO ===
        addCabecalhoInstitucional(document, "FICHA INDIVIDUAL DO AGENTE");

        // Nome do Agente em destaque
        Paragraph nomeAgente = new Paragraph(gcm.getNome().toUpperCase(),
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_PRIMARIA));
        nomeAgente.setAlignment(Element.ALIGN_CENTER);
        nomeAgente.setSpacingBefore(10);
        document.add(nomeAgente);

        Paragraph matriculaInfo = new Paragraph("Matrícula: " + gcm.getMatricula() + " | " +
            (gcm.getPosto() != null ? gcm.getPosto().getDescricao() : "GCM") + " | " +
            (gcm.getSituacao() != null ? gcm.getSituacao().getDescricao() : ""),
            FontFactory.getFont(FontFactory.HELVETICA, 10, COR_CINZA_TEXTO));
        matriculaInfo.setAlignment(Element.ALIGN_CENTER);
        matriculaInfo.setSpacingAfter(15);
        document.add(matriculaInfo);

        // === DADOS PESSOAIS/FUNCIONAIS ===
        if (incluirDadosPessoais) {
            addSecaoTituloInst(document, "DADOS FUNCIONAIS", COR_SECUNDARIA);

            PdfPTable tblFunc = new PdfPTable(4);
            tblFunc.setWidthPercentage(100);
            tblFunc.setWidths(new float[]{1.5f, 2f, 1.5f, 2f});
            tblFunc.setSpacingAfter(10);

            addDadoCellPdf(tblFunc, "Lotação:", gcm.getLotacao() != null ? gcm.getLotacao() : "-");
            addDadoCellPdf(tblFunc, "Data Admissão:", gcm.getDataAdmissao() != null ? gcm.getDataAdmissao().format(DATE_FORMATTER) : "-");
            addDadoCellPdf(tblFunc, "Tempo Serviço:", gcm.getTempoServicoFormatado());
            addDadoCellPdf(tblFunc, "Status:", gcm.getAtivo() != null && gcm.getAtivo() ? "ATIVO" : "INATIVO");
            document.add(tblFunc);

            addSecaoTituloInst(document, "DOCUMENTAÇÃO", new java.awt.Color(59, 130, 246));

            PdfPTable tblDoc = new PdfPTable(4);
            tblDoc.setWidthPercentage(100);
            tblDoc.setWidths(new float[]{1.5f, 2f, 1.5f, 2f});
            tblDoc.setSpacingAfter(10);

            String cnhStatus = gcm.isCnhVencida() ? " ⚠️ VENCIDA" : gcm.isCnhProximaVencer() ? " ⚠️ VENCENDO" : "";
            String porteStatus = gcm.isPorteVencido() ? " ⚠️ VENCIDO" : gcm.isPorteProximoVencer() ? " ⚠️ VENCENDO" : "";

            addDadoCellPdf(tblDoc, "CNH:", gcm.getCnhCategoria() != null ? gcm.getCnhCategoria() : "-");
            addDadoCellPdf(tblDoc, "Validade CNH:", (gcm.getCnhValidade() != null ? gcm.getCnhValidade().format(DATE_FORMATTER) : "-") + cnhStatus);
            addDadoCellPdf(tblDoc, "Porte Arma:", gcm.getPossuiPorteArma() != null && gcm.getPossuiPorteArma() ? "SIM" : "NÃO");
            addDadoCellPdf(tblDoc, "Validade Porte:", (gcm.getValidadePorte() != null ? gcm.getValidadePorte().format(DATE_FORMATTER) : "-") + porteStatus);
            document.add(tblDoc);

            // Alertas
            if (gcm.temAlerta()) {
                PdfPTable alertTable = new PdfPTable(1);
                alertTable.setWidthPercentage(100);
                alertTable.setSpacingBefore(10);
                alertTable.setSpacingAfter(10);

                StringBuilder alertas = new StringBuilder();
                if (gcm.isCnhVencida()) alertas.append("• CNH VENCIDA\n");
                else if (gcm.isCnhProximaVencer()) alertas.append("• CNH próxima de vencer\n");
                if (gcm.isPorteVencido()) alertas.append("• Porte de Arma VENCIDO\n");
                else if (gcm.isPorteProximoVencer()) alertas.append("• Porte de Arma próximo de vencer\n");
                if (gcm.isAvaliacaoPsicologicaVencida()) alertas.append("• Avaliação Psicológica VENCIDA\n");
                else if (gcm.isAvaliacaoPsicologicaProximaVencer()) alertas.append("• Avaliação Psicológica próxima de vencer\n");
                if (gcm.isTreinamentoTiroVencido()) alertas.append("• Treinamento de Tiro VENCIDO\n");
                else if (gcm.isTreinamentoTiroProximoVencer()) alertas.append("• Treinamento de Tiro próximo de vencer\n");

                PdfPCell alertCell = new PdfPCell(new Phrase(alertas.toString().trim(),
                    FontFactory.getFont(FontFactory.HELVETICA, 9, COR_VERMELHO)));
                alertCell.setBackgroundColor(new java.awt.Color(254, 242, 242));
                alertCell.setPadding(10);
                alertCell.setBorderColor(COR_VERMELHO);
                alertTable.addCell(alertCell);
                document.add(alertTable);
            }
        }

        // === HISTÓRICO DE TALÕES ===
        if (incluirTaloes && !taloes.isEmpty()) {
            addSecaoTituloInst(document, "HISTÓRICO DE TALÕES (" + taloes.size() + " registros)", COR_PRIMARIA);

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.2f, 1.5f, 2.5f, 2.5f, 1f, 1f});

            String[] colunas = {"Número", "Data/Hora", "Natureza", "Local", "Viatura", "Status"};
            for (String coluna : colunas) {
                addHeaderCellInst(table, coluna);
            }

            boolean alt = false;
            int maxRows = Math.min(taloes.size(), 50); // Limitar a 50 registros no PDF
            for (int i = 0; i < maxRows; i++) {
                Talao talao = taloes.get(i);
                java.awt.Color bgColor = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;

                addDataCellInst(table, talao.getNumero(), bgColor, Element.ALIGN_CENTER);
                addDataCellInst(table, talao.getDataHoraAbertura().format(FORMATTER), bgColor, Element.ALIGN_CENTER);
                addDataCellInst(table, talao.getNatureza() != null ? abreviar(talao.getNatureza().getDescricao(), 28) : "-", bgColor, Element.ALIGN_LEFT);
                addDataCellInst(table, abreviar(talao.getLocal(), 28), bgColor, Element.ALIGN_LEFT);
                addDataCellInst(table, talao.getViatura() != null ? talao.getViatura().getPrefixo() : "-", bgColor, Element.ALIGN_CENTER);

                String status = talao.getStatus().name();
                java.awt.Color statusColor = status.equals("FECHADO") ? COR_VERDE : COR_VERMELHO;
                addDataCellInstColor(table, status, bgColor, statusColor);

                alt = !alt;
            }
            document.add(table);

            if (taloes.size() > 50) {
                Paragraph more = new Paragraph("... e mais " + (taloes.size() - 50) + " registros. Exporte em Excel para ver todos.",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, COR_CINZA_TEXTO));
                more.setSpacingBefore(5);
                document.add(more);
            }

            // Naturezas mais atendidas
            @SuppressWarnings("unchecked")
            Map<String, Long> porNatureza = (Map<String, Long>) estatisticas.get("porNatureza");
            if (porNatureza != null && !porNatureza.isEmpty()) {
                Paragraph natTitulo = new Paragraph("Naturezas mais atendidas:",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, COR_SECUNDARIA));
                natTitulo.setSpacingBefore(15);
                natTitulo.setSpacingAfter(5);
                document.add(natTitulo);

                PdfPTable natTable = new PdfPTable(2);
                natTable.setWidthPercentage(50);
                natTable.setHorizontalAlignment(Element.ALIGN_LEFT);
                natTable.setWidths(new float[]{4f, 1f});

                int count = 0;
                for (Map.Entry<String, Long> entry : porNatureza.entrySet()) {
                    if (count++ >= 10) break; // Top 10
                    addDataCellInst(natTable, entry.getKey(), java.awt.Color.WHITE, Element.ALIGN_LEFT);
                    addDataCellInst(natTable, String.valueOf(entry.getValue()), java.awt.Color.WHITE, Element.ALIGN_CENTER);
                }
                document.add(natTable);
            }
        }

        // === RODAPÉ ===
        addRodapeRelatorio(document);

        document.close();
        return out.toByteArray();
    }

    private void addDadoCellPdf(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, COR_CINZA_TEXTO)));
        labelCell.setBackgroundColor(COR_CINZA_CLARO);
        labelCell.setPadding(5);
        labelCell.setBorderColor(new java.awt.Color(226, 229, 235));
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value,
            FontFactory.getFont(FontFactory.HELVETICA, 9, new java.awt.Color(45, 52, 67))));
        valueCell.setPadding(5);
        valueCell.setBorderColor(new java.awt.Color(226, 229, 235));
        table.addCell(valueCell);
    }

    // ========== MÉTODOS AUXILIARES PARA LAYOUT INSTITUCIONAL ==========

    private void addCabecalhoInstitucional(Document document, String titulo) throws DocumentException {
        // Linha superior com cor institucional
        PdfPTable headerBar = new PdfPTable(1);
        headerBar.setWidthPercentage(100);
        PdfPCell barCell = new PdfPCell();
        barCell.setBackgroundColor(COR_PRIMARIA);
        barCell.setFixedHeight(8);
        barCell.setBorder(Rectangle.NO_BORDER);
        headerBar.addCell(barCell);
        document.add(headerBar);

        // Título da instituição
        Paragraph inst = new Paragraph("GUARDA CIVIL MUNICIPAL DE JALES",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_PRIMARIA));
        inst.setAlignment(Element.ALIGN_CENTER);
        inst.setSpacingBefore(15);
        document.add(inst);

        // Subtítulo
        Paragraph sistema = new Paragraph("Sistema de Controle Operacional",
            FontFactory.getFont(FontFactory.HELVETICA, 10, COR_CINZA_TEXTO));
        sistema.setAlignment(Element.ALIGN_CENTER);
        sistema.setSpacingAfter(10);
        document.add(sistema);

        // Título do relatório
        Paragraph tituloRel = new Paragraph(titulo,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COR_SECUNDARIA));
        tituloRel.setAlignment(Element.ALIGN_CENTER);
        tituloRel.setSpacingAfter(5);
        document.add(tituloRel);

        // Data de geração
        Paragraph dataGeracao = new Paragraph("Gerado em: " + LocalDateTime.now().format(FORMATTER),
            FontFactory.getFont(FontFactory.HELVETICA, 9, COR_CINZA_TEXTO));
        dataGeracao.setAlignment(Element.ALIGN_CENTER);
        document.add(dataGeracao);
    }

    private void addKpiCellInst(PdfPTable table, String label, String value, java.awt.Color color) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.BOX);
        cell.setBorderColor(new java.awt.Color(226, 229, 235)); // gray-200
        cell.setBorderWidth(1f);
        cell.setPadding(10);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(java.awt.Color.WHITE);

        Paragraph pValue = new Paragraph(value,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, color));
        pValue.setAlignment(Element.ALIGN_CENTER);

        Paragraph pLabel = new Paragraph(label,
            FontFactory.getFont(FontFactory.HELVETICA, 8, COR_CINZA_TEXTO));
        pLabel.setAlignment(Element.ALIGN_CENTER);

        cell.addElement(pValue);
        cell.addElement(pLabel);
        table.addCell(cell);
    }

    private void addHeaderCellInst(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
        cell.setBackgroundColor(COR_PRIMARIA);
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderColor(COR_SECUNDARIA);
        table.addCell(cell);
    }

    private void addDataCellInst(PdfPTable table, String text, java.awt.Color bgColor, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
            FontFactory.getFont(FontFactory.HELVETICA, 8, new java.awt.Color(45, 52, 67))));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(6);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderColor(new java.awt.Color(226, 229, 235));
        table.addCell(cell);
    }

    private void addDataCellInstColor(PdfPTable table, String text, java.awt.Color bgColor, java.awt.Color textColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textColor)));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderColor(new java.awt.Color(226, 229, 235));
        table.addCell(cell);
    }

    private void addRodapeRelatorio(Document document) throws DocumentException {
        Paragraph rodape = new Paragraph();
        rodape.setSpacingBefore(20);

        // Linha separadora
        Paragraph linha = new Paragraph("_".repeat(120),
            FontFactory.getFont(FontFactory.HELVETICA, 6, new java.awt.Color(200, 200, 200)));
        linha.setAlignment(Element.ALIGN_CENTER);
        document.add(linha);

        // Texto do rodapé
        Paragraph textoRodape = new Paragraph(
            "Control GCM - Sistema de Gestão Operacional | Documento gerado automaticamente | " +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")),
            FontFactory.getFont(FontFactory.HELVETICA, 8, COR_CINZA_TEXTO));
        textoRodape.setAlignment(Element.ALIGN_CENTER);
        textoRodape.setSpacingBefore(5);
        document.add(textoRodape);
    }

    // ==================== RELATORIOS DE CHECKLISTS ====================

    public byte[] gerarExcelChecklists(List<ViaturaChecklist> checklists) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Checklists de Viaturas");

        // Estilos
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);

        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        CellStyle okStyle = workbook.createCellStyle();
        okStyle.cloneStyleFrom(dataStyle);
        okStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        okStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle atencaoStyle = workbook.createCellStyle();
        atencaoStyle.cloneStyleFrom(dataStyle);
        atencaoStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        atencaoStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle problemaStyle = workbook.createCellStyle();
        problemaStyle.cloneStyleFrom(dataStyle);
        problemaStyle.setFillForegroundColor(IndexedColors.CORAL.getIndex());
        problemaStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Cabecalho
        Row headerRow = sheet.createRow(0);
        String[] colunas = {
            "Data/Hora", "Viatura", "Tipo", "KM", "Responsavel", "Status Geral",
            "Pneus", "Farois", "Lanternas", "Retrovisores", "Lataria", "Vidros",
            "Giroflex", "Sirene", "Estepe", "Macaco", "Triangulo", "Extintor",
            "Documentos", "Limp.Int", "Limp.Ext", "A/C", "Radio",
            "Combustivel", "Oleo", "Agua", "Avaria", "Observacoes"
        };

        for (int i = 0; i < colunas.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(colunas[i]);
            cell.setCellStyle(headerStyle);
        }

        // Dados
        int rowNum = 1;
        for (ViaturaChecklist c : checklists) {
            Row row = sheet.createRow(rowNum++);
            int col = 0;

            createDataCell(row, col++, c.getDataHora().format(FORMATTER), dataStyle);
            createDataCell(row, col++, c.getViatura().getPrefixo() + " - " + c.getViatura().getPlaca(), dataStyle);
            createDataCell(row, col++, c.getTipo().name(), dataStyle);
            createDataCell(row, col++, String.valueOf(c.getKmRegistrado()), dataStyle);
            createDataCell(row, col++, c.getResponsavel() != null ? c.getResponsavel().getNome() : "-", dataStyle);
            createStatusCell(row, col++, c.getStatusGeral(), okStyle, atencaoStyle, problemaStyle, dataStyle);

            // Itens do checklist
            createStatusCell(row, col++, formatStatus(c.getPneus()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getFarois()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getLanternas()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getRetrovisores()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getLataria()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getVidros()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getGiroflex()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getSirene()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getEstepe()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getMacaco()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getTriangulo()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getExtintor()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getDocumentos()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getLimpezaInterna()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getLimpezaExterna()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getArCondicionado()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getRadio()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getNivelCombustivel()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getNivelOleo()), okStyle, atencaoStyle, problemaStyle, dataStyle);
            createStatusCell(row, col++, formatStatus(c.getNivelAgua()), okStyle, atencaoStyle, problemaStyle, dataStyle);

            createDataCell(row, col++, c.getPossuiAvaria() ? "SIM: " + (c.getDescricaoAvaria() != null ? c.getDescricaoAvaria() : "") : "Nao", dataStyle);
            createDataCell(row, col++, c.getObservacoes() != null ? c.getObservacoes() : "", dataStyle);
        }

        // Ajustar larguras
        for (int i = 0; i < colunas.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    private void createDataCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void createStatusCell(Row row, int col, String value, CellStyle okStyle,
                                  CellStyle atencaoStyle, CellStyle problemaStyle, CellStyle defaultStyle) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        if ("OK".equals(value)) {
            cell.setCellStyle(okStyle);
        } else if ("ATENCAO".equals(value)) {
            cell.setCellStyle(atencaoStyle);
        } else if ("PROBLEMA".equals(value)) {
            cell.setCellStyle(problemaStyle);
        } else {
            cell.setCellStyle(defaultStyle);
        }
    }

    private String formatStatus(StatusItem status) {
        if (status == null) return "-";
        switch (status) {
            case OK: return "OK";
            case ATENCAO: return "ATENCAO";
            case PROBLEMA: return "PROBLEMA";
            default: return "-";
        }
    }

    public byte[] gerarPdfChecklists(List<ViaturaChecklist> checklists) throws DocumentException, IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        // === CABECALHO INSTITUCIONAL ===
        addCabecalhoInstitucional(document, "RELATÓRIO DE CHECKLISTS DE VIATURAS");

        // === KPIs ===
        long total = checklists.size();
        long comProblemas = checklists.stream().filter(c -> c.contarProblemas() > 0).count();
        long comAtencao = checklists.stream().filter(c -> c.contarAtencao() > 0 && c.contarProblemas() == 0).count();
        long comAvaria = checklists.stream().filter(ViaturaChecklist::getPossuiAvaria).count();

        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(80);
        kpiTable.setSpacingBefore(15);
        kpiTable.setSpacingAfter(20);
        kpiTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        addKpiCellInst(kpiTable, "Total", String.valueOf(total), COR_SECUNDARIA);
        addKpiCellInst(kpiTable, "Com Problemas", String.valueOf(comProblemas), COR_VERMELHO);
        addKpiCellInst(kpiTable, "Atencao", String.valueOf(comAtencao), COR_AMARELO);
        addKpiCellInst(kpiTable, "Com Avaria", String.valueOf(comAvaria), COR_VERMELHO);
        document.add(kpiTable);

        // === TABELA DE DADOS ===
        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 1f, 0.8f, 0.8f, 1.5f, 0.7f, 0.7f, 0.7f, 0.7f, 2f});

        String[] colunas = {"Data/Hora", "Viatura", "Tipo", "KM", "Responsavel", "Status", "Probl.", "Atenc.", "Avaria", "Obs"};
        for (String coluna : colunas) {
            addHeaderCellInst(table, coluna);
        }

        boolean alt = false;
        for (ViaturaChecklist c : checklists) {
            java.awt.Color bgColor = alt ? COR_CINZA_CLARO : java.awt.Color.WHITE;

            addDataCellInst(table, c.getDataHora().format(FORMATTER), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, c.getViatura().getPrefixo(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, c.getTipo().name(), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, String.valueOf(c.getKmRegistrado()), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, c.getResponsavel() != null ? abreviar(c.getResponsavel().getNome(), 15) : "-", bgColor, Element.ALIGN_LEFT);

            // Status com cor
            String status = c.getStatusGeral();
            java.awt.Color statusColor = "PROBLEMA".equals(status) ? COR_VERMELHO :
                                          "ATENCAO".equals(status) ? COR_AMARELO : COR_VERDE;
            addDataCellInstColor(table, status, bgColor, statusColor);

            addDataCellInst(table, String.valueOf(c.contarProblemas()), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, String.valueOf(c.contarAtencao()), bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, c.getPossuiAvaria() ? "Sim" : "Nao", bgColor, Element.ALIGN_CENTER);
            addDataCellInst(table, c.getObservacoes() != null ? abreviar(c.getObservacoes(), 25) : "-", bgColor, Element.ALIGN_LEFT);

            alt = !alt;
        }
        document.add(table);

        // === RODAPE ===
        addRodapeRelatorio(document);

        document.close();
        return outputStream.toByteArray();
    }

    public byte[] gerarPdfChecklistIndividual(ViaturaChecklist checklist) throws DocumentException, IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 30, 30, 40, 40);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        // === CABECALHO INSTITUCIONAL ===
        addCabecalhoInstitucional(document, "CHECKLIST DE VIATURA");

        // === DADOS DO CHECKLIST ===
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingBefore(15);
        infoTable.setSpacingAfter(15);
        infoTable.setWidths(new float[]{1f, 1f});

        com.lowagie.text.Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, COR_CINZA_TEXTO);
        com.lowagie.text.Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.BLACK);

        addInfoRow(infoTable, "Viatura:", checklist.getViatura().getPrefixo() + " - " + checklist.getViatura().getPlaca(), labelFont, valueFont);
        addInfoRow(infoTable, "Modelo:", checklist.getViatura().getModelo() != null ? checklist.getViatura().getModelo() : "-", labelFont, valueFont);
        addInfoRow(infoTable, "Data/Hora:", checklist.getDataHora().format(FORMATTER), labelFont, valueFont);
        addInfoRow(infoTable, "Tipo:", checklist.getTipo().name(), labelFont, valueFont);
        addInfoRow(infoTable, "KM Registrado:", String.valueOf(checklist.getKmRegistrado()), labelFont, valueFont);
        addInfoRow(infoTable, "Responsavel:", checklist.getResponsavel() != null ? checklist.getResponsavel().getNome() : "-", labelFont, valueFont);

        document.add(infoTable);

        // === STATUS GERAL ===
        String statusGeral = checklist.getStatusGeral();
        java.awt.Color statusColor = "PROBLEMA".equals(statusGeral) ? COR_VERMELHO :
                                      "ATENCAO".equals(statusGeral) ? COR_AMARELO : COR_VERDE;

        Paragraph statusPara = new Paragraph();
        statusPara.add(new Chunk("Status Geral: ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, COR_PRIMARIA)));
        statusPara.add(new Chunk(statusGeral + " (" + checklist.contarProblemas() + " problemas, " + checklist.contarAtencao() + " atencao)",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, statusColor)));
        statusPara.setSpacingAfter(15);
        document.add(statusPara);

        // === ITENS DO CHECKLIST ===
        Paragraph tituloItens = new Paragraph("ITENS VERIFICADOS",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COR_PRIMARIA));
        tituloItens.setSpacingBefore(10);
        tituloItens.setSpacingAfter(10);
        document.add(tituloItens);

        PdfPTable itensTable = new PdfPTable(4);
        itensTable.setWidthPercentage(100);
        itensTable.setWidths(new float[]{2.5f, 1f, 2.5f, 1f});

        // Parte Externa
        addChecklistItemRow(itensTable, "Pneus", checklist.getPneus());
        addChecklistItemRow(itensTable, "Farois", checklist.getFarois());
        addChecklistItemRow(itensTable, "Lanternas", checklist.getLanternas());
        addChecklistItemRow(itensTable, "Retrovisores", checklist.getRetrovisores());
        addChecklistItemRow(itensTable, "Lataria", checklist.getLataria());
        addChecklistItemRow(itensTable, "Vidros", checklist.getVidros());

        // Equipamentos
        addChecklistItemRow(itensTable, "Giroflex", checklist.getGiroflex());
        addChecklistItemRow(itensTable, "Sirene", checklist.getSirene());

        // Itens Obrigatorios
        addChecklistItemRow(itensTable, "Estepe", checklist.getEstepe());
        addChecklistItemRow(itensTable, "Macaco", checklist.getMacaco());
        addChecklistItemRow(itensTable, "Triangulo", checklist.getTriangulo());
        addChecklistItemRow(itensTable, "Extintor", checklist.getExtintor());

        // Documentacao
        addChecklistItemRow(itensTable, "Documentos", checklist.getDocumentos());

        // Interior
        addChecklistItemRow(itensTable, "Limpeza Interna", checklist.getLimpezaInterna());
        addChecklistItemRow(itensTable, "Limpeza Externa", checklist.getLimpezaExterna());
        addChecklistItemRow(itensTable, "Ar Condicionado", checklist.getArCondicionado());
        addChecklistItemRow(itensTable, "Radio", checklist.getRadio());

        // Niveis
        addChecklistItemRow(itensTable, "Combustivel", checklist.getNivelCombustivel());
        addChecklistItemRow(itensTable, "Oleo", checklist.getNivelOleo());
        addChecklistItemRow(itensTable, "Agua", checklist.getNivelAgua());

        document.add(itensTable);

        // === AVARIA ===
        if (checklist.getPossuiAvaria()) {
            Paragraph tituloAvaria = new Paragraph("AVARIA REGISTRADA",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COR_VERMELHO));
            tituloAvaria.setSpacingBefore(20);
            tituloAvaria.setSpacingAfter(10);
            document.add(tituloAvaria);

            if (checklist.getDescricaoAvaria() != null && !checklist.getDescricaoAvaria().isEmpty()) {
                Paragraph descAvaria = new Paragraph(checklist.getDescricaoAvaria(),
                        FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.BLACK));
                descAvaria.setSpacingAfter(10);
                document.add(descAvaria);
            }

            // Foto da avaria
            if (checklist.temFoto()) {
                try {
                    Paragraph fotoLabel = new Paragraph("Foto da Avaria:",
                            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, COR_CINZA_TEXTO));
                    fotoLabel.setSpacingBefore(10);
                    fotoLabel.setSpacingAfter(5);
                    document.add(fotoLabel);

                    com.lowagie.text.Image img = com.lowagie.text.Image.getInstance(checklist.getFotoAvaria());
                    // Redimensionar para caber na pagina
                    float maxWidth = 400;
                    float maxHeight = 300;
                    if (img.getWidth() > maxWidth || img.getHeight() > maxHeight) {
                        img.scaleToFit(maxWidth, maxHeight);
                    }

                    // Usar tabela para forcar a imagem a ser renderizada inline
                    PdfPTable imgTable = new PdfPTable(1);
                    imgTable.setWidthPercentage(100);
                    imgTable.setSpacingAfter(15);
                    PdfPCell imgCell = new PdfPCell(img);
                    imgCell.setBorder(0);
                    imgCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    imgCell.setPadding(10);
                    imgTable.addCell(imgCell);
                    document.add(imgTable);
                } catch (Exception e) {
                    log.warn("Erro ao adicionar imagem ao PDF: {}", e.getMessage());
                }
            }
        }

        // === OBSERVACOES ===
        if (checklist.getObservacoes() != null && !checklist.getObservacoes().isEmpty()) {
            Paragraph tituloObs = new Paragraph("OBSERVACOES",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COR_PRIMARIA));
            tituloObs.setSpacingBefore(20);
            tituloObs.setSpacingAfter(10);
            document.add(tituloObs);

            Paragraph obs = new Paragraph(checklist.getObservacoes(),
                    FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.BLACK));
            document.add(obs);
        }

        // === RODAPE ===
        addRodapeRelatorio(document);

        document.close();
        return outputStream.toByteArray();
    }

    private void addInfoRow(PdfPTable table, String label, String value,
                            com.lowagie.text.Font labelFont, com.lowagie.text.Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(0);
        labelCell.setPadding(3);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(0);
        valueCell.setPadding(3);
        table.addCell(valueCell);
    }

    private void addChecklistItemRow(PdfPTable table, String item, StatusItem status) {
        String statusText = formatStatus(status);
        java.awt.Color statusColor = java.awt.Color.GRAY;
        if (status == StatusItem.OK) {
            statusColor = COR_VERDE;
        } else if (status == StatusItem.ATENCAO) {
            statusColor = COR_AMARELO;
        } else if (status == StatusItem.PROBLEMA) {
            statusColor = COR_VERMELHO;
        }

        PdfPCell itemCell = new PdfPCell(new Phrase(item,
                FontFactory.getFont(FontFactory.HELVETICA, 9, java.awt.Color.BLACK)));
        itemCell.setBorder(0);
        itemCell.setPadding(4);
        itemCell.setBackgroundColor(COR_CINZA_CLARO);
        table.addCell(itemCell);

        PdfPCell statusCell = new PdfPCell(new Phrase(statusText,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, statusColor)));
        statusCell.setBorder(0);
        statusCell.setPadding(4);
        statusCell.setBackgroundColor(COR_CINZA_CLARO);
        statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(statusCell);
    }

    // ========== RELATÓRIOS MARIA DA PENHA ==========

    public byte[] gerarExcelVitimasMariaPenha(List<VitimaMariaPenha> vitimas) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Vitimas Maria da Penha");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleBlue(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // Titulo
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE VÍTIMAS - LEI MARIA DA PENHA");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            // Data
            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + vitimas.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

            // Cabecalho
            Row headerRow = sheet.createRow(3);
            String[] colunas = {"Nome", "CPF", "Telefone", "Bairro", "Endereco", "Status Visita", "Ultima Visita", "Medidas Vigentes", "Total Visitas", "Ativa"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
            int rowNum = 4;
            for (VitimaMariaPenha v : vitimas) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, v.getNome(), dataStyle);
                createCell(row, 1, v.getCpf() != null ? v.getCpf() : "-", dataStyle);
                createCell(row, 2, v.getTelefone() != null ? v.getTelefone() : "-", dataStyle);
                createCell(row, 3, v.getBairro() != null ? v.getBairro() : "-", dataStyle);
                createCell(row, 4, v.getEnderecoCompleto() != null ? v.getEnderecoCompleto() : "-", dataStyle);
                createCell(row, 5, v.getStatusVisitaDescricao() != null ? v.getStatusVisitaDescricao() : "-", dataStyle);
                createCell(row, 6, v.getDataUltimaVisita() != null ? v.getDataUltimaVisita().format(FORMATTER) : "Nunca", dataStyle);
                createCell(row, 7, String.valueOf(v.countMedidasVigentes()), dataStyle);
                createCell(row, 8, String.valueOf(v.getVisitas() != null ? v.getVisitas().size() : 0), dataStyle);
                createCell(row, 9, v.getAtiva() ? "Sim" : "Nao", dataStyle);
            }

            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfVitimasMariaPenha(List<VitimaMariaPenha> vitimas) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        // Titulo
        Paragraph titulo = new Paragraph("RELATÓRIO DE VÍTIMAS - LEI MARIA DA PENHA",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, java.awt.Color.DARK_GRAY));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + vitimas.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(15);
        document.add(subtitulo);

        // Tabela
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2.5f, 1.5f, 1.5f, 1.5f, 1.2f, 1.2f, 0.8f});

        // Cabecalho
        String[] headers = {"Nome", "CPF", "Telefone", "Bairro", "Status", "Ultima Visita", "Ativa"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
            cell.setBackgroundColor(COR_PRIMARIA);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        // Dados
        for (VitimaMariaPenha v : vitimas) {
            addPdfCell(table, v.getNome(), 9);
            addPdfCell(table, v.getCpf() != null ? v.getCpf() : "-", 9);
            addPdfCell(table, v.getTelefone() != null ? v.getTelefone() : "-", 9);
            addPdfCell(table, v.getBairro() != null ? v.getBairro() : "-", 9);
            addPdfCell(table, v.getStatusVisitaDescricao() != null ? v.getStatusVisitaDescricao() : "-", 9);
            addPdfCell(table, v.getDataUltimaVisita() != null ? v.getDataUltimaVisita().format(DATE_FORMATTER) : "Nunca", 9);
            addPdfCell(table, v.getAtiva() ? "Sim" : "Nao", 9);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    public byte[] gerarExcelVisitasMariaPenha(List<VisitaMariaPenha> visitas) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Visitas Maria da Penha");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleBlue(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE VISITAS - LEI MARIA DA PENHA");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + visitas.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 8));

            Row headerRow = sheet.createRow(3);
            String[] colunas = {"Data/Hora", "Vitima", "GCM", "Viatura", "Situacao", "Vitima Presente", "Agressor Visto", "Local", "Observacoes"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 4;
            for (VisitaMariaPenha v : visitas) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, v.getDataHoraFormatada(), dataStyle);
                createCell(row, 1, v.getVitima().getNome(), dataStyle);
                createCell(row, 2, v.getGcm().getNome(), dataStyle);
                createCell(row, 3, v.getViatura() != null ? v.getViatura().getPrefixo() : "-", dataStyle);
                createCell(row, 4, v.getSituacao().getDescricao(), dataStyle);
                createCell(row, 5, v.getVitimaPresente() ? "Sim" : "Nao", dataStyle);
                createCell(row, 6, v.getAgressorVisto() ? "Sim" : "Nao", dataStyle);
                createCell(row, 7, v.getLocalEncontro() != null ? v.getLocalEncontro() : "-", dataStyle);
                createCell(row, 8, v.getObservacoes() != null ? v.getObservacoes() : "-", dataStyle);
            }

            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfVisitasMariaPenha(List<VisitaMariaPenha> visitas) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Paragraph titulo = new Paragraph("RELATÓRIO DE VISITAS - LEI MARIA DA PENHA",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, java.awt.Color.DARK_GRAY));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + visitas.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(15);
        document.add(subtitulo);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 2f, 1.5f, 1f, 1.5f, 1f, 1f});

        String[] headers = {"Data/Hora", "Vitima", "GCM", "Viatura", "Situacao", "Presente", "Agressor"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
            cell.setBackgroundColor(COR_PRIMARIA);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (VisitaMariaPenha v : visitas) {
            addPdfCell(table, v.getDataHoraFormatada(), 8);
            addPdfCell(table, v.getVitima().getNome(), 8);
            addPdfCell(table, v.getGcm().getNome(), 8);
            addPdfCell(table, v.getViatura() != null ? v.getViatura().getPrefixo() : "-", 8);
            addPdfCell(table, v.getSituacao().getDescricao(), 8);
            addPdfCell(table, v.getVitimaPresente() ? "Sim" : "Nao", 8);
            addPdfCell(table, v.getAgressorVisto() ? "Sim" : "Nao", 8);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    public byte[] gerarExcelMedidasProtetivas(List<MedidaProtetiva> medidas) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Medidas Protetivas");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleBlue(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE MEDIDAS PROTETIVAS - LEI MARIA DA PENHA");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + medidas.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 8));

            Row headerRow = sheet.createRow(3);
            String[] colunas = {"Numero Processo", "Vitima", "Tipo", "Data Expedicao", "Data Validade", "Status", "Juizo", "Vara", "Distancia Minima"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 4;
            for (MedidaProtetiva m : medidas) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, m.getNumeroProcesso(), dataStyle);
                createCell(row, 1, m.getVitima().getNome(), dataStyle);
                createCell(row, 2, m.getTipo().getDescricao(), dataStyle);
                createCell(row, 3, m.getDataExpedicaoFormatada(), dataStyle);
                createCell(row, 4, m.getDataValidadeFormatada(), dataStyle);
                createCell(row, 5, m.getStatus().getDescricao(), dataStyle);
                createCell(row, 6, m.getJuizo() != null ? m.getJuizo() : "-", dataStyle);
                createCell(row, 7, m.getVara() != null ? m.getVara() : "-", dataStyle);
                createCell(row, 8, m.getDistanciaMinima() != null ? m.getDistanciaMinima() + "m" : "-", dataStyle);
            }

            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfMedidasProtetivas(List<MedidaProtetiva> medidas) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Paragraph titulo = new Paragraph("RELATÓRIO DE MEDIDAS PROTETIVAS - LEI MARIA DA PENHA",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, java.awt.Color.DARK_GRAY));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + medidas.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(15);
        document.add(subtitulo);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 2f, 1.5f, 1.2f, 1.2f, 1.2f, 1f});

        String[] headers = {"Processo", "Vitima", "Tipo", "Expedicao", "Validade", "Status", "Dist."};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
            cell.setBackgroundColor(COR_PRIMARIA);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (MedidaProtetiva m : medidas) {
            addPdfCell(table, m.getNumeroProcesso(), 8);
            addPdfCell(table, m.getVitima().getNome(), 8);
            addPdfCell(table, m.getTipo().getDescricao(), 8);
            addPdfCell(table, m.getDataExpedicaoFormatada(), 8);
            addPdfCell(table, m.getDataValidadeFormatada(), 8);
            addPdfCell(table, m.getStatus().getDescricao(), 8);
            addPdfCell(table, m.getDistanciaMinima() != null ? m.getDistanciaMinima() + "m" : "-", 8);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    public byte[] gerarExcelOcorrenciasMariaPenha(List<OcorrenciaMariaPenha> ocorrencias) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Ocorrencias Maria da Penha");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleBlue(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATÓRIO DE OCORRÊNCIAS - LEI MARIA DA PENHA");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + ocorrencias.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

            Row headerRow = sheet.createRow(3);
            String[] colunas = {"Data/Hora", "Vitima", "Tipo", "GCM", "Local", "Agressor Preso", "BO", "Delegacia", "Hospital", "Descricao"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 4;
            for (OcorrenciaMariaPenha o : ocorrencias) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, o.getDataHoraFormatada(), dataStyle);
                createCell(row, 1, o.getVitima().getNome(), dataStyle);
                createCell(row, 2, o.getTipo().getDescricao(), dataStyle);
                createCell(row, 3, o.getGcm().getNome(), dataStyle);
                createCell(row, 4, o.getLocalOcorrencia() != null ? o.getLocalOcorrencia() : "-", dataStyle);
                createCell(row, 5, o.getAgressorPreso() ? "Sim" : "Nao", dataStyle);
                createCell(row, 6, o.getBoletimOcorrencia() != null ? o.getBoletimOcorrencia() : "-", dataStyle);
                createCell(row, 7, o.getDelegacia() != null ? o.getDelegacia() : "-", dataStyle);
                createCell(row, 8, o.getHospital() != null ? o.getHospital() : "-", dataStyle);
                createCell(row, 9, o.getDescricao() != null ? o.getDescricao() : "-", dataStyle);
            }

            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfOcorrenciasMariaPenha(List<OcorrenciaMariaPenha> ocorrencias) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Paragraph titulo = new Paragraph("RELATÓRIO DE OCORRÊNCIAS - LEI MARIA DA PENHA",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, java.awt.Color.DARK_GRAY));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + ocorrencias.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(15);
        document.add(subtitulo);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.3f, 1.8f, 1.5f, 1.5f, 1.8f, 0.8f, 1f});

        String[] headers = {"Data/Hora", "Vitima", "Tipo", "GCM", "Local", "Preso", "BO"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
            cell.setBackgroundColor(COR_PRIMARIA);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (OcorrenciaMariaPenha o : ocorrencias) {
            addPdfCell(table, o.getDataHoraFormatada(), 8);
            addPdfCell(table, o.getVitima().getNome(), 8);
            addPdfCell(table, o.getTipo().getDescricao(), 8);
            addPdfCell(table, o.getGcm().getNome(), 8);
            addPdfCell(table, o.getLocalOcorrencia() != null ? o.getLocalOcorrencia() : "-", 8);
            addPdfCell(table, o.getAgressorPreso() ? "Sim" : "Nao", 8);
            addPdfCell(table, o.getBoletimOcorrencia() != null ? o.getBoletimOcorrencia() : "-", 8);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    public byte[] gerarExcelResumoMariaPenha(Map<String, Object> relatorio, int mes, int ano) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Resumo Maria da Penha");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleBlue(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle labelStyle = workbook.createCellStyle();
            Font labelFont = workbook.createFont();
            labelFont.setBold(true);
            labelStyle.setFont(labelFont);

            String[] meses = {"", "Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho",
                    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RESUMO MENSAL - LEI MARIA DA PENHA - " + meses[mes] + "/" + ano);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER));
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 3));

            // KPIs
            int rowNum = 3;
            addKpiRow(sheet, rowNum++, "Total de Visitas", relatorio.get("totalVisitas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Vitimas Visitadas", relatorio.get("vitimasVisitadas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Total de Ocorrencias", relatorio.get("totalOcorrencias"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Alertas Registrados", relatorio.get("alertas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Medidas Expedidas", relatorio.get("medidasExpedidas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Vitimas Cadastradas", relatorio.get("vitimasCadastradas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Encaminhados a Delegacia", relatorio.get("encaminhadosDelegacia"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Encaminhados ao Hospital", relatorio.get("encaminhadosHospital"), labelStyle, dataStyle);

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void addKpiRow(Sheet sheet, int rowNum, String label, Object value, CellStyle labelStyle, CellStyle dataStyle) {
        Row row = sheet.createRow(rowNum);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(labelStyle);

        Cell valueCell = row.createCell(1);
        valueCell.setCellValue(value != null ? value.toString() : "0");
        valueCell.setCellStyle(dataStyle);
    }

    public byte[] gerarPdfResumoMariaPenha(Map<String, Object> relatorio, int mes, int ano) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        String[] meses = {"", "Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};

        Paragraph titulo = new Paragraph("RESUMO MENSAL - LEI MARIA DA PENHA",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, java.awt.Color.DARK_GRAY));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph periodo = new Paragraph(meses[mes] + " / " + ano,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_PRIMARIA));
        periodo.setAlignment(Element.ALIGN_CENTER);
        periodo.setSpacingAfter(5);
        document.add(periodo);

        Paragraph dataGeracao = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        dataGeracao.setAlignment(Element.ALIGN_CENTER);
        dataGeracao.setSpacingAfter(20);
        document.add(dataGeracao);

        // Tabela de KPIs
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(80);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.setWidths(new float[]{2f, 1f});

        addResumoRow(table, "Total de Visitas Realizadas", relatorio.get("totalVisitas"));
        addResumoRow(table, "Vitimas Visitadas (distintas)", relatorio.get("vitimasVisitadas"));
        addResumoRow(table, "Total de Ocorrencias", relatorio.get("totalOcorrencias"));
        addResumoRow(table, "Alertas Registrados (situacoes criticas)", relatorio.get("alertas"));
        addResumoRow(table, "Medidas Protetivas Expedidas", relatorio.get("medidasExpedidas"));
        addResumoRow(table, "Novas Vitimas Cadastradas", relatorio.get("vitimasCadastradas"));
        addResumoRow(table, "Encaminhamentos a Delegacia", relatorio.get("encaminhadosDelegacia"));
        addResumoRow(table, "Encaminhamentos ao Hospital", relatorio.get("encaminhadosHospital"));

        document.add(table);

        // Rodape
        document.add(new Paragraph("\n"));
        Paragraph rodape = new Paragraph("GUARDA CIVIL MUNICIPAL - JALES/SP",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, java.awt.Color.GRAY));
        rodape.setAlignment(Element.ALIGN_CENTER);
        document.add(rodape);

        document.close();
        return out.toByteArray();
    }

    private void addResumoRow(PdfPTable table, String label, Object value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label,
                FontFactory.getFont(FontFactory.HELVETICA, 11, java.awt.Color.BLACK)));
        labelCell.setPadding(10);
        labelCell.setBackgroundColor(COR_CINZA_CLARO);
        labelCell.setBorder(Rectangle.BOX);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value.toString() : "0",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_PRIMARIA)));
        valueCell.setPadding(10);
        valueCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        valueCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        valueCell.setBorder(Rectangle.BOX);
        table.addCell(valueCell);
    }

    // Metodos auxiliares para estilos
    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        font.setColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createHeaderStyleBlue(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void addPdfCell(PdfPTable table, String text, int fontSize) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
                FontFactory.getFont(FontFactory.HELVETICA, fontSize, java.awt.Color.BLACK)));
        cell.setPadding(5);
        cell.setBorder(Rectangle.BOX);
        table.addCell(cell);
    }

    // ========== RELATORIOS RONDA ESCOLAR ==========

    private static final java.awt.Color COR_RONDA_ESCOLAR = new java.awt.Color(15, 118, 110); // Teal #0f766e

    public byte[] gerarExcelEscolasRondaEscolar(List<Escola> escolas) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Escolas - Ronda Escolar");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleTeal(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATORIO DE ESCOLAS - RONDA ESCOLAR");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + escolas.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 8));

            Row headerRow = sheet.createRow(3);
            String[] colunas = {"Nome", "Tipo", "Endereco", "Bairro", "Latitude", "Longitude", "Prioridade", "Ativa", "Ultima Ronda"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 4;
            for (Escola e : escolas) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, e.getNome(), dataStyle);
                createCell(row, 1, e.getTipo() != null ? e.getTipo().getDescricao() : "-", dataStyle);
                createCell(row, 2, e.getEndereco() != null ? e.getEndereco() : "-", dataStyle);
                createCell(row, 3, e.getBairro() != null ? e.getBairro() : "-", dataStyle);
                createCell(row, 4, e.getLatitude() != null ? e.getLatitude().toString() : "-", dataStyle);
                createCell(row, 5, e.getLongitude() != null ? e.getLongitude().toString() : "-", dataStyle);
                createCell(row, 6, e.getPrioridadeRonda() != null ? String.valueOf(e.getPrioridadeRonda()) : "-", dataStyle);
                createCell(row, 7, e.getAtiva() ? "Sim" : "Nao", dataStyle);
                createCell(row, 8, e.getUltimaRondaFormatada() != null ? e.getUltimaRondaFormatada() : "Nunca", dataStyle);
            }

            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfEscolasRondaEscolar(List<Escola> escolas) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Paragraph titulo = new Paragraph("RELATORIO DE ESCOLAS - RONDA ESCOLAR",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COR_RONDA_ESCOLAR));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + escolas.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(15);
        document.add(subtitulo);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2.5f, 1.2f, 2f, 1.5f, 0.8f, 0.8f, 1.2f});

        String[] headers = {"Nome", "Tipo", "Endereco", "Bairro", "Prio", "Ativa", "Ultima Ronda"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
            cell.setBackgroundColor(COR_RONDA_ESCOLAR);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (Escola e : escolas) {
            addPdfCell(table, e.getNome(), 8);
            addPdfCell(table, e.getTipo() != null ? e.getTipo().getDescricao() : "-", 8);
            addPdfCell(table, e.getEndereco() != null ? abreviar(e.getEndereco(), 25) : "-", 8);
            addPdfCell(table, e.getBairro() != null ? e.getBairro() : "-", 8);
            addPdfCell(table, e.getPrioridadeRonda() != null ? String.valueOf(e.getPrioridadeRonda()) : "-", 8);
            addPdfCell(table, e.getAtiva() ? "Sim" : "Nao", 8);
            addPdfCell(table, e.getUltimaRondaFormatada() != null ? e.getUltimaRondaFormatada() : "Nunca", 8);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    public byte[] gerarExcelRondasEscolar(List<RondaEscolar> rondas) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Rondas Escolares");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleTeal(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATORIO DE RONDAS - RONDA ESCOLAR");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + rondas.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

            Row headerRow = sheet.createRow(3);
            String[] colunas = {"Data/Hora", "Escola", "GCM", "Viatura", "Status", "Situacao Local", "Latitude", "Longitude", "Duracao", "Observacoes"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 4;
            for (RondaEscolar r : rondas) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, r.getDataHora() != null ? r.getDataHora().format(FORMATTER) : "-", dataStyle);
                createCell(row, 1, r.getEscola() != null ? r.getEscola().getNome() : "-", dataStyle);
                createCell(row, 2, r.getGcm() != null ? r.getGcm().getNome() : "-", dataStyle);
                createCell(row, 3, r.getViatura() != null ? r.getViatura().getPrefixo() : "-", dataStyle);
                createCell(row, 4, r.getStatus() != null ? r.getStatus().getDescricao() : "-", dataStyle);
                createCell(row, 5, r.getSituacaoLocal() != null ? r.getSituacaoLocal().getDescricao() : "-", dataStyle);
                createCell(row, 6, r.getLatitudeCheckin() != null ? r.getLatitudeCheckin().toString() : "-", dataStyle);
                createCell(row, 7, r.getLongitudeCheckin() != null ? r.getLongitudeCheckin().toString() : "-", dataStyle);
                createCell(row, 8, r.getDuracaoMinutos() != null ? r.getDuracaoMinutos() + " min" : "-", dataStyle);
                createCell(row, 9, r.getObservacoes() != null ? r.getObservacoes() : "-", dataStyle);
            }

            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfRondasEscolar(List<RondaEscolar> rondas) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Paragraph titulo = new Paragraph("RELATORIO DE RONDAS - RONDA ESCOLAR",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COR_RONDA_ESCOLAR));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + rondas.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(15);
        document.add(subtitulo);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 2f, 1.8f, 1f, 1.2f, 1.2f, 1f});

        String[] headers = {"Data/Hora", "Escola", "GCM", "Viatura", "Status", "Situacao", "Duracao"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
            cell.setBackgroundColor(COR_RONDA_ESCOLAR);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (RondaEscolar r : rondas) {
            addPdfCell(table, r.getDataHora() != null ? r.getDataHora().format(FORMATTER) : "-", 8);
            addPdfCell(table, r.getEscola() != null ? abreviar(r.getEscola().getNome(), 25) : "-", 8);
            addPdfCell(table, r.getGcm() != null ? r.getGcm().getNome() : "-", 8);
            addPdfCell(table, r.getViatura() != null ? r.getViatura().getPrefixo() : "-", 8);
            addPdfCell(table, r.getStatus() != null ? r.getStatus().getDescricao() : "-", 8);
            addPdfCell(table, r.getSituacaoLocal() != null ? r.getSituacaoLocal().getDescricao() : "-", 8);
            addPdfCell(table, r.getDuracaoMinutos() != null ? r.getDuracaoMinutos() + " min" : "-", 8);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    public byte[] gerarExcelOcorrenciasEscolar(List<OcorrenciaEscolar> ocorrencias) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Ocorrencias - Ronda Escolar");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyleTeal(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RELATORIO DE OCORRENCIAS - RONDA ESCOLAR");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + ocorrencias.size());
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

            Row headerRow = sheet.createRow(3);
            String[] colunas = {"Data/Hora", "Escola", "Tipo", "Gravidade", "Envolvidos", "Descricao", "Providencias", "Acomp. Concluido", "GCM", "Viatura"};

            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 4;
            for (OcorrenciaEscolar o : ocorrencias) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, o.getDataHora() != null ? o.getDataHora().format(FORMATTER) : "-", dataStyle);
                createCell(row, 1, o.getRonda() != null && o.getRonda().getEscola() != null ? o.getRonda().getEscola().getNome() : "-", dataStyle);
                createCell(row, 2, o.getTipo() != null ? o.getTipo().getDescricao() : "-", dataStyle);
                createCell(row, 3, o.getGravidade() != null ? o.getGravidade().getDescricao() : "-", dataStyle);
                createCell(row, 4, o.getEnvolvidos() != null ? o.getEnvolvidos() : "-", dataStyle);
                createCell(row, 5, o.getDescricao() != null ? o.getDescricao() : "-", dataStyle);
                createCell(row, 6, o.getProvidencias() != null ? o.getProvidencias() : "-", dataStyle);
                createCell(row, 7, o.getAcompanhamentoConcluido() != null && o.getAcompanhamentoConcluido() ? "Sim" : "Nao", dataStyle);
                createCell(row, 8, o.getRonda() != null && o.getRonda().getGcm() != null ? o.getRonda().getGcm().getNome() : "-", dataStyle);
                createCell(row, 9, o.getRonda() != null && o.getRonda().getViatura() != null ? o.getRonda().getViatura().getPrefixo() : "-", dataStyle);
            }

            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfOcorrenciasEscolar(List<OcorrenciaEscolar> ocorrencias) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Paragraph titulo = new Paragraph("RELATORIO DE OCORRENCIAS - RONDA ESCOLAR",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COR_RONDA_ESCOLAR));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER) + " | Total: " + ocorrencias.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(15);
        document.add(subtitulo);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.3f, 2f, 1.5f, 1f, 2f, 1.5f, 1f});

        String[] headers = {"Data/Hora", "Escola", "Tipo", "Gravidade", "Descricao", "GCM", "Acomp."};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE)));
            cell.setBackgroundColor(COR_RONDA_ESCOLAR);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (OcorrenciaEscolar o : ocorrencias) {
            addPdfCell(table, o.getDataHora() != null ? o.getDataHora().format(FORMATTER) : "-", 8);
            addPdfCell(table, o.getRonda() != null && o.getRonda().getEscola() != null ? abreviar(o.getRonda().getEscola().getNome(), 25) : "-", 8);
            addPdfCell(table, o.getTipo() != null ? o.getTipo().getDescricao() : "-", 8);
            addPdfCell(table, o.getGravidade() != null ? o.getGravidade().getDescricao() : "-", 8);
            addPdfCell(table, o.getDescricao() != null ? abreviar(o.getDescricao(), 30) : "-", 8);
            addPdfCell(table, o.getRonda() != null && o.getRonda().getGcm() != null ? o.getRonda().getGcm().getNome() : "-", 8);
            addPdfCell(table, o.getAcompanhamentoConcluido() != null && o.getAcompanhamentoConcluido() ? "Sim" : "Nao", 8);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    public byte[] gerarExcelResumoRondaEscolar(Map<String, Object> relatorio, int mes, int ano) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Resumo Ronda Escolar");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle labelStyle = workbook.createCellStyle();
            Font labelFont = workbook.createFont();
            labelFont.setBold(true);
            labelStyle.setFont(labelFont);

            String[] meses = {"", "Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho",
                    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RESUMO MENSAL - RONDA ESCOLAR - " + meses[mes] + "/" + ano);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            Row dateRow = sheet.createRow(1);
            dateRow.createCell(0).setCellValue("Gerado em: " + LocalDate.now().format(DATE_FORMATTER));
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 3));

            // KPIs
            int rowNum = 3;
            addKpiRow(sheet, rowNum++, "Total de Rondas", relatorio.get("totalRondas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Escolas Visitadas", relatorio.get("escolasVisitadas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Total de Escolas Ativas", relatorio.get("totalEscolas"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Percentual de Cobertura", relatorio.get("percentualCobertura"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Media de Rondas/Dia", relatorio.get("mediaRondasPorDia"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Total de Ocorrencias", relatorio.get("totalOcorrencias"), labelStyle, dataStyle);
            addKpiRow(sheet, rowNum++, "Escolas sem Ronda no Mes", relatorio.get("escolasSemRonda"), labelStyle, dataStyle);

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] gerarPdfResumoRondaEscolar(Map<String, Object> relatorio, int mes, int ano) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        String[] meses = {"", "Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};

        Paragraph titulo = new Paragraph("RESUMO MENSAL - RONDA ESCOLAR",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, COR_RONDA_ESCOLAR));
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        document.add(titulo);

        Paragraph periodo = new Paragraph(meses[mes] + " / " + ano,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_RONDA_ESCOLAR));
        periodo.setAlignment(Element.ALIGN_CENTER);
        periodo.setSpacingAfter(5);
        document.add(periodo);

        Paragraph dataGeracao = new Paragraph("Gerado em: " + LocalDate.now().format(DATE_FORMATTER),
                FontFactory.getFont(FontFactory.HELVETICA, 10, java.awt.Color.GRAY));
        dataGeracao.setAlignment(Element.ALIGN_CENTER);
        dataGeracao.setSpacingAfter(20);
        document.add(dataGeracao);

        // Tabela de KPIs
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(80);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.setWidths(new float[]{2f, 1f});

        addResumoRowTeal(table, "Total de Rondas Realizadas", relatorio.get("totalRondas"));
        addResumoRowTeal(table, "Escolas Visitadas (distintas)", relatorio.get("escolasVisitadas"));
        addResumoRowTeal(table, "Total de Escolas Ativas", relatorio.get("totalEscolas"));
        addResumoRowTeal(table, "Percentual de Cobertura", relatorio.get("percentualCobertura"));
        addResumoRowTeal(table, "Media de Rondas por Dia", relatorio.get("mediaRondasPorDia"));
        addResumoRowTeal(table, "Total de Ocorrencias", relatorio.get("totalOcorrencias"));
        addResumoRowTeal(table, "Escolas sem Ronda no Mes", relatorio.get("escolasSemRonda"));

        document.add(table);

        // Rodape
        document.add(new Paragraph("\n"));
        Paragraph rodape = new Paragraph("GUARDA CIVIL MUNICIPAL - JALES/SP",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, java.awt.Color.GRAY));
        rodape.setAlignment(Element.ALIGN_CENTER);
        document.add(rodape);

        document.close();
        return out.toByteArray();
    }

    private void addResumoRowTeal(PdfPTable table, String label, Object value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label,
                FontFactory.getFont(FontFactory.HELVETICA, 11, java.awt.Color.BLACK)));
        labelCell.setPadding(10);
        labelCell.setBackgroundColor(COR_CINZA_CLARO);
        labelCell.setBorder(Rectangle.BOX);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value.toString() : "0",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_RONDA_ESCOLAR)));
        valueCell.setPadding(10);
        valueCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        valueCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        valueCell.setBorder(Rectangle.BOX);
        table.addCell(valueCell);
    }

    private CellStyle createHeaderStyleTeal(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.TEAL.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
