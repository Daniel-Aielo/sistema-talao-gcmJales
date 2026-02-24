package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Talao;
import com.demo.MVPGCM.model.Manutencao;
import com.demo.MVPGCM.model.Abastecimento;
import com.demo.MVPGCM.model.Gcm;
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
        } catch (Exception e) {}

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
            } catch (Exception e) {}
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
            } catch (Exception e) {}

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
            } catch (Exception e) {}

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
            } catch (Exception e) {}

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
}
