package example.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@Controller
public class DefaultController {

  @GetMapping("/")
  public String index() {
      log.trace("Enter:");
      log.trace("Endpoint: {}", "/");
      log.trace("Exit:");
      return "forward:/index.html";
  }
}