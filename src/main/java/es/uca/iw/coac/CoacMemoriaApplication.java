package es.uca.iw.coac;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet("lumo/lumo.css")
@StyleSheet("coac.css")
public class CoacMemoriaApplication implements AppShellConfigurator {

	public static void main(String[] args) {
		SpringApplication.run(CoacMemoriaApplication.class, args);
	}

}
