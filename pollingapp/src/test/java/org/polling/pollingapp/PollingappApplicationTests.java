package org.polling.pollingapp;

import org.junit.jupiter.api.Test;
import org.polling.pollingapp.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class PollingappApplicationTests {

	@Autowired
	private WebApplicationContext context;

	@Test
	void contextLoads() {
	}

	@Test
	void pollReadAccessDistinguishesPublicAndPersonalLists() throws Exception {
		MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
		User user = new User();
		user.setId(1L);
		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null,
				List.of());

		mvc.perform(get("/api/polls/all")).andExpect(status().isOk());
		mvc.perform(get("/api/polls/my")).andExpect(status().is4xxClientError());
		mvc.perform(get("/api/polls/saved")).andExpect(status().is4xxClientError());
		mvc.perform(get("/api/polls/my").with(authentication(authentication))).andExpect(status().isOk());
	}

}
