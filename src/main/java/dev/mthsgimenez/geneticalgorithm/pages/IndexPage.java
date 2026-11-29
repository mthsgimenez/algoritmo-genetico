package dev.mthsgimenez.geneticalgorithm.pages;

import dev.mthsgimenez.geneticalgorithm.core.DeliveryPoint;
import dev.mthsgimenez.geneticalgorithm.core.GeneticAlgorithm;
import dev.mthsgimenez.geneticalgorithm.core.Individual;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/")
class IndexPage {

    @GetMapping("")
    public String getIndex() {

        List<DeliveryPoint> pontos = new ArrayList<>();

        pontos.add(new DeliveryPoint(2.0, 3.0));
        pontos.add(new DeliveryPoint(5.0, 8.0));
        pontos.add(new DeliveryPoint(8.0, 4.0));
        pontos.add(new DeliveryPoint(6.0, 1.0));
        pontos.add(new DeliveryPoint(1.0, 7.0));
        pontos.add(new DeliveryPoint(9.0, 9.0));
        pontos.add(new DeliveryPoint(3.0, 5.0));

        GeneticAlgorithm ag = new GeneticAlgorithm();

        Individual melhor = ag.run(0.02, 1000, 100, pontos, 3);

        System.out.println("\nMelhor rota encontrada: ");
        for (DeliveryPoint ponto : melhor.getRoute()) {
            System.out.print("(" + ponto.getX() + ", " + ponto.getY() + ") -> ");
        }

        DeliveryPoint p = melhor.getRoute().getFirst();
        System.out.print("(" + p.getX() + ", " + p.getY() + ") -> ");

        System.out.println(
                "Distancia total: " +
                        melhor.calculateDistance()
        );

        return "index";
    }
}
