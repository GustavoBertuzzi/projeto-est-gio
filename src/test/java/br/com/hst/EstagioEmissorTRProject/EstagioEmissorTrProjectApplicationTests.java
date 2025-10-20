package br.com.hst.EstagioEmissorTRProject;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = br.com.hst.interniship.EstagioEmissorTrProjectApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EstagioEmissorTrProjectApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
		// Sanity check: MockMvc bean should be available when context loads
		assert mockMvc != null;
	}

}
