package dev.dynadev.townyalerts.service;

import com.palmergames.bukkit.towny.event.NewDayEvent;
import com.palmergames.bukkit.towny.event.economy.TownEntersBankruptcyEvent;
import com.palmergames.bukkit.towny.event.town.TownRuinedEvent;
import com.palmergames.bukkit.towny.object.Town;
import dev.dynadev.townyalerts.model.*;
import java.time.Instant;

public final class TownyEventService {
    public NewDaySummary snapshot(NewDayEvent e){return new NewDaySummary(Instant.ofEpochMilli(e.getTime()),e.getTownUpkeepCollected(),e.getNationUpkeepCollected(),e.getBankruptedTowns(),e.getFallenTowns(),e.getFallenNations());}
    public BankruptcyAlert snapshot(TownEntersBankruptcyEvent e){Town t=e.getTown();return new BankruptcyAlert(Instant.now(),t.getName(),mayor(t),nation(t),balance(e),t.getResidents().size());}
    public RuinAlert snapshot(TownRuinedEvent e){Town t=e.getTown();return new RuinAlert(Instant.now(),t.getName(),e.getOldMayorName(),nation(t),t.getResidents().size());}
    private static String mayor(Town t){try{return t.hasMayor()?t.getMayor().getName():null;}catch(RuntimeException ex){return null;}}
    private static String nation(Town t){try{return t.hasNation()?t.getNation().getName():null;}catch(Exception ex){return null;}}
    private static Double balance(TownEntersBankruptcyEvent e){try{return e.getTownBankAccount().getHoldingBalance();}catch(RuntimeException ex){return null;}}
}
