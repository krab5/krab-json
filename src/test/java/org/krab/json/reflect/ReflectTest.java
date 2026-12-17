package org.krab.json.reflect;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.krab.json.*;
import org.krab.json.exception.JsonSchemaException;

class ReflectTest {
	Person p1, p2, p3;
	Employee e1, e2, e3;
	PayrollLine pl1, pl2, pl3;
	Payroll pr1;

	@BeforeEach
	void setUp() throws Exception {
		p1 = new Person("Abcdef", "Ghijkl", Optional.empty());
		p2 = new Person("Aceg", "Mnopq", Optional.of(Gender.YES));
		p3 = new Person("Zyxw", "Rstu", Optional.of(Gender.NO));
		
		e1 = new Employee(p1, new JsonifiableDate(LocalDateTime.of(2026, 3, 15, 10, 39)), 4000);
		e2 = new Employee(p2, new JsonifiableDate(LocalDateTime.of(2025, 5, 5, 11, 41)), 7000);
		e3 = new Employee(p3, new JsonifiableDate(LocalDateTime.of(2018, 11, 9, 6, 54)), 2000);
		
		pl1 = new PayrollLine(e1, 4000, Optional.of(1000));
		pl2 = new PayrollLine(e2, 7000, Optional.empty());
		pl3 = new PayrollLine(e3, 2000, Optional.of(500));
		
		pr1 = new Payroll(List.of(pl1, pl2, pl3), List.of("ABC", "DEF"), Optional.empty());
	}

	@Test
	void testObjectGet() throws JsonSchemaException {
		JsonNode p1wtd = JsonNode.create(p1, p1.toJson(JsonFactory.DEFAULT_FACTORY));
		assertEquals("Abcdef", p1wtd
				.get("first_name")
				.getSupport());
	}
	
	@Test
	void testObjectCannotGet() throws JsonSchemaException {
		JsonNode p1wtd = JsonNode.create(p1, p1.toJson(JsonFactory.DEFAULT_FACTORY));
		assertThrows(JsonSchemaException.class, () ->
			p1wtd.get("fist_nam")
				 .getSupport());
	}
	
	@Test
	void testObjectGetObjectGet() throws JsonSchemaException {
		JsonNode e3wdt = JsonNode.create(e3, e3.toJson(JsonFactory.DEFAULT_FACTORY));
		assertEquals("Rstu", e3wdt
				.get("person")
				.get("last_name")
				.getSupport());
	}
	
	@Test
	void testObjectCannotGetObjectGet() {
		JsonNode e1wdt = JsonNode.create(e1, e1.toJson(JsonFactory.DEFAULT_FACTORY));
		assertThrows(JsonSchemaException.class, () -> e1wdt
				.get("xxx")
				.get("last_name")
				.getSupport());
	}
	
	@Test
	void testObjectGetObjectCannotGet() {
		JsonNode e1wdt = JsonNode.create(e1, e1.toJson(JsonFactory.DEFAULT_FACTORY));
		assertThrows(JsonSchemaException.class, () -> e1wdt
				.get("person")
				.get("xxx")
				.getSupport());
	}
	
	@Test
	void testArrayGet() throws JsonSchemaException {
		JsonNode pr1wdt = JsonNode.create(pr1, pr1.toJson(JsonFactory.DEFAULT_FACTORY));
		assertEquals("DEF", pr1wdt
				.get("budget_lines")
				.get(1)
				.getSupport());
	}
	
	@Test
	void testNominal1() throws JsonSchemaException {
		JsonNode pr1wdt = JsonNode.create(pr1, pr1.toJson(JsonFactory.DEFAULT_FACTORY));
		assertEquals(Gender.YES, pr1wdt
				.get("payroll_lines")
				.get(1)
				.get("employee")
				.get("person")
				.get("gender")
				.get()
				.getSupport());
	}

}
