package de.bytestore.system.view.system;


import com.vaadin.flow.router.Route;
import de.bytestore.system.components.system.StatisticsCard;
import io.jmix.flowui.view.*;

@Route(value = "system", layout = DefaultMainViewParent.class)
@ViewController(id = "system_SystemView")
@ViewDescriptor(path = "system-view.xml")
public class SystemView extends StandardView {
    @ViewComponent
    private StatisticsCard memory;

    @ViewComponent
    private StatisticsCard disk;

    @ViewComponent
    private StatisticsCard cpu;
}