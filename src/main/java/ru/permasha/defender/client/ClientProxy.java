package ru.permasha.defender.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.permasha.defender.events.ClientModEvents;

public class ClientProxy extends CommonProxy{

    public void commonInit() {

    }

    public void clientInit() {
        MinecraftForge.EVENT_BUS.register(ClientModEvents.class);
    }

}
