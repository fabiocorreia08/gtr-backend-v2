package br.gov.cmb.gtr.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.model.Empregado;
import br.gov.cmb.gtr.repository.EmpregadoRepository;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRXlsExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.engine.JREmptyDataSource;

@Service
public class RelatorioService {

	@Autowired
	private EmpregadoRepository empregadoRepository;

	public byte[] gerarRelatorio(String formato) throws Exception {

		List<Empregado> lista = empregadoRepository.findAll();

		Map<String, Object> params = new HashMap<>();
		params.put("titulo", "Empregados em Regime de Trabalho Remoto");
		params.put("dataGeracao", LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

		InputStream jasperStream = getClass().getResourceAsStream("/relatorios/empregados.jrxml");
		JasperReport report = JasperCompileManager.compileReport(jasperStream);

		JasperPrint print;

		if (lista.isEmpty()) {
			// Força o Jasper a usar a banda NoData
			print = JasperFillManager.fillReport(report, params, new JREmptyDataSource());
		} else {
			JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(lista);
			print = JasperFillManager.fillReport(report, params, dataSource);
		}

		if (formato.equalsIgnoreCase("pdf")) {
			return JasperExportManager.exportReportToPdf(print);
		}

		if (formato.equalsIgnoreCase("xls")) {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			JRXlsExporter exporter = new JRXlsExporter();
			exporter.setExporterInput(new SimpleExporterInput(print));
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
			exporter.exportReport();
			return out.toByteArray();
		}

		throw new IllegalArgumentException("Formato inválido");
	}
}
