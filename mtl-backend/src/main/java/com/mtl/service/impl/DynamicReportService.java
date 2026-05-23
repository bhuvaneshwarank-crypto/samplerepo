package com.mtl.service.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

public class DynamicReportService {

	public static void generateReport() throws Exception {

		// =====================================================
		// DYNAMIC HEADERS
		// =====================================================

		List<String> fundHeaders = List.of("HW", "IAF", "IEF", "PEN");

		// =====================================================
		// ROW DATA
		// =====================================================

		Collection<Map<String, ?>> rows = new ArrayList<>();

		Map<String, Object> row1 = new HashMap<>();

		row1.put("id", "1001");
		row1.put("hoursClass", "WORK");
		row1.put("hours", 50.00);

		row1.put("HW", 748.20);
		row1.put("IAF", 57.60);
		row1.put("IEF", 66.00);
		row1.put("PEN", 196.20);

		rows.add(row1);

		Map<String, Object> row2 = new HashMap<>();

		row2.put("id", "1002");
		row2.put("hoursClass", "SHOP");
		row2.put("hours", 25.00);

		row2.put("HW", 320.00);
		row2.put("IAF", 22.00);
		row2.put("IEF", 11.00);
		row2.put("PEN", 80.00);

		rows.add(row2);

		// =====================================================
		// LOAD JRXML
		// =====================================================

		InputStream inputStream = DynamicReportService.class
				.getResourceAsStream("/templates/dynamic_table_template.jrxml");

		String jrxml = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

		// =====================================================
		// ADD DYNAMIC FIELDS
		// =====================================================


		StringBuilder dynamicFields = new StringBuilder();

		for (String header : fundHeaders) {

		    dynamicFields.append("""
		        <field name="%s" class="java.lang.Double"/>
		    """.formatted(header));
		}
		jrxml = jrxml.replace("</subDataset>", dynamicFields + "\n</subDataset>");

		// =====================================================
		// BUILD DYNAMIC COLUMNS
		// =====================================================

		StringBuilder dynamicColumns = new StringBuilder();
		

		for (String header : fundHeaders) {

		    dynamicColumns.append("""
		    
		    <column kind="single" width="80">

		        <columnHeader height="20">

		            <element kind="staticText"
		                     x="0"
		                     y="0"
		                     width="80"
		                     height="20">

		                <text><![CDATA[%s]]></text>

		            </element>

		        </columnHeader>

		        <detailCell height="20">

		            <element kind="textField"
		                     x="0"
		                     y="0"
		                     width="80"
		                     height="20">

		                <expression><![CDATA[$F{%s}]]></expression>

		            </element>

		        </detailCell>

		    </column>

		    """.formatted(header, header));
		}

		// =====================================================
		// PLACEHOLDER COLUMN
		// =====================================================

//		String placeholder = """
//				<column kind="single" uuid="730c817c-8e14-491f-8131-8bbcf955d714" width="1">
//				    <detailCell height="20"/>
//				</column>
//				""";

		jrxml = jrxml.replace("<DYNAMIC_COLUMNS/>", dynamicColumns.toString());

		// =====================================================
		// DEBUG GENERATED XML
		// =====================================================

		System.out.println(jrxml);

		// =====================================================
		// COMPILE REPORT
		// =====================================================

		JasperReport jasperReport = JasperCompileManager
				.compileReport(new ByteArrayInputStream(jrxml.getBytes(StandardCharsets.UTF_8)));

		// =====================================================
		// DATASOURCE
		// =====================================================

		JRMapCollectionDataSource dataSource = new JRMapCollectionDataSource(rows);

		Map<String, Object> params = new HashMap<>();

		params.put("TABLE_DATASOURCE", dataSource);

		// =====================================================
		// FILL REPORT
		// =====================================================

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, new JREmptyDataSource());

		// =====================================================
		// EXPORT PDF
		// =====================================================

		String output = System.getProperty("user.home") + "/Desktop/dynamic_report.pdf";

		JasperExportManager.exportReportToPdfFile(jasperPrint, output);

		System.out.println("PDF Generated : " + output);
	}
}