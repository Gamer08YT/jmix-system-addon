package de.bytestore.system.view.system;


import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.router.Route;
import de.bytestore.system.components.system.StatisticsCard;
import de.bytestore.system.service.SystemStatsService;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "system", layout = DefaultMainViewParent.class)
@ViewController(id = "system_SystemView")
@ViewDescriptor(path = "system-view.xml")
public class SystemView extends StandardView {
    @Autowired
    private SystemStatsService systemStatsService;

    @ViewComponent
    private StatisticsCard memory;

    @ViewComponent
    private StatisticsCard disk;

    @ViewComponent
    private StatisticsCard cpu;

    @Subscribe
    public void onAttachEvent(final AttachEvent event) {

    }

    @Subscribe
    public void onDetachEvent(final DetachEvent event) {

    }


}