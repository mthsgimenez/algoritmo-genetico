package dev.mthsgimenez.geneticalgorithm.pages;

import dev.mthsgimenez.geneticalgorithm.pages.dto.GeneticAlgorithmParameters;
import dev.mthsgimenez.geneticalgorithm.service.GeneticAlgorithmService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
class IndexPage {

    private final GeneticAlgorithmService geneticAlgorithmService;

    IndexPage(GeneticAlgorithmService geneticAlgorithmService) {
        this.geneticAlgorithmService = geneticAlgorithmService;
    }

    @GetMapping("")
    public String getIndex(Model model) {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        model.addAttribute("parameters", parameters);
        model.addAttribute("pointsJson", parameters.getPointsJson());
        return "index";
    }

    @PostMapping("run")
    public String run(@ModelAttribute GeneticAlgorithmParameters parameters,
                      BindingResult bindingResult,
                      Model model) {
        if (parameters.getPointsJson() == null || parameters.getPointsJson().isBlank()) {
            parameters.setPointsJson(GeneticAlgorithmParameters.defaultPointsJson());
        }
        model.addAttribute("parameters", parameters);
        model.addAttribute("pointsJson", parameters.getPointsJson());

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Revise os valores informados no formulário.");
            return "index";
        }

        try {
            var solution = geneticAlgorithmService.optimize(parameters);
            model.addAttribute("solution", solution);
            model.addAttribute("routeJson", geneticAlgorithmService.toRouteJson(solution.fullRoute()));
            model.addAttribute("snapshotsJson", geneticAlgorithmService.toSnapshotsJson(solution.algorithmResult().getGenerationSnapshots()));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
        }

        return "index";
    }
}
