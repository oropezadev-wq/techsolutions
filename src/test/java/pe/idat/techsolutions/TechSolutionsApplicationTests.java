package pe.idat.techsolutions;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pe.idat.techsolutions.reporte.ServicioReportes;
import pe.idat.techsolutions.reporte.ServicioReportesProxy;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@SpringBootTest
class TechSolutionsApplicationTests {

    @Autowired
    private ServicioReportes reportes;

    @Test
    void elSistemaArrancaYLosReportesPasanPorElProxy() {
        assertInstanceOf(ServicioReportesProxy.class, reportes);
    }
}
