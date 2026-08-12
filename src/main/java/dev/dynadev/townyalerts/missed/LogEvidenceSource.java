package dev.dynadev.townyalerts.missed;
import java.time.Instant;
public interface LogEvidenceSource { boolean confirmsCycle(Instant expected,long toleranceMillis); }
