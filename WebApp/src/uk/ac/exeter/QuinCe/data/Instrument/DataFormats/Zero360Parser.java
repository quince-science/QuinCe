package uk.ac.exeter.QuinCe.data.Instrument.DataFormats;

public class Zero360Parser extends PositionParser {

  public Zero360Parser(PositionSpecification specification) {
    super(specification);
  }

  @Override
  public double parsePosition(String value, String hemisphere)
    throws PositionParseException {

    double parsed;

    try {
      parsed = Double.parseDouble(value);
    } catch (NumberFormatException e) {
      throw new PositionParseException(value);
    }

    if (parsed < 0) {
      throw new PositionParseException(parsed);
    }

    if (parsed >= 360D) {
      throw new PositionParseException(value);
    }

    if (parsed > 180) {
      parsed = (360 - parsed) * -1;
    }

    return parsed;
  }
}
