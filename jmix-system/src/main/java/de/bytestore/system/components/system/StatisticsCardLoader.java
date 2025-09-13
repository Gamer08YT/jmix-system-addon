package de.bytestore.system.components.system;

import io.jmix.flowui.xml.layout.loader.AbstractComponentLoader;

public class StatisticsCardLoader extends AbstractComponentLoader<StatisticsCard> {
    @Override
    protected StatisticsCard createComponent() {
        return factory.create(StatisticsCard.class);
    }

    @Override
    public void loadComponent() {
        loadDouble(element, "minValue", resultComponent::setMin);
        loadDouble(element, "maxValue", resultComponent::setMax);

        loadString(element, "title", resultComponent::setTitle);

        loadString(element, "icon", resultComponent::setIcon);
        loadString(element, "image", resultComponent::setImage);

        componentLoader().loadSizeAttributes(resultComponent, element);
    }
}
