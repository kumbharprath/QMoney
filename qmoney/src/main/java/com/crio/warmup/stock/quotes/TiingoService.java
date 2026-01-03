
package com.crio.warmup.stock.quotes;

import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.springframework.web.client.RestTemplate;

public class TiingoService implements StockQuotesService {
  private final RestTemplate restTemplate;

  protected TiingoService(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }


  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Implement getStockQuote method below that was also declared in the interface.
  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException{
        String url = buildUri(symbol, from, to);
        return readStockCandles(url);
      }

  // @Override
  // public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to) {
  //     return readStockCandles(symbol, from, to);
  // }


  // Note:
  // 1. You can move the code from PortfolioManagerImpl#getStockQuote inside newly created method.
  // 2. Run the tests using command below and make sure it passes.
  //    ./gradlew test --tests TiingoServiceTest


  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Write a method to create appropriate url to call the Tiingo API.
  protected String buildUri(String symbol, LocalDate startDate, LocalDate endDate) {
    String uriTemplate = "https://api.tiingo.com/tiingo/daily/$SYMBOL/prices?"
         + "startDate=$STARTDATE&endDate=$ENDDATE&token=$APIKEY";

    String uri = uriTemplate
                 .replace("$SYMBOL", symbol)
                 .replace("$STARTDATE", startDate.toString())
                 .replace("$ENDDATE", endDate.toString())
                 .replace("$APIKEY", getToken());

    return uri;
  }

//   public List<Candle> readStockCandles(String symbol, LocalDate from, LocalDate to) {
//     String uri = buildUri(symbol, from, to);
//     TiingoCandle[] candles = restTemplate.getForObject(uri, TiingoCandle[].class);

//     if (candles == null || candles.length == 0) {
//         throw new RuntimeException("No data returned from Tiingo API for symbol: " + symbol);
//     }
//     return Arrays.asList(candles);
// }

public List<Candle> readStockCandles(String uri) throws JsonProcessingException {
  String response = restTemplate.getForObject(uri, String.class);

  ObjectMapper mapper = new ObjectMapper();
  mapper.registerModule(new JavaTimeModule());

  TiingoCandle[] candles = mapper.readValue(response, TiingoCandle[].class);

  if (candles == null || candles.length == 0) {
    throw new RuntimeException("No data returned from Tiingo API for symbol: " + uri);
  }

  return Arrays.asList(candles);
}


  public static String getToken(){
    return "2513cd15f9a2c71b1779c1e95e35c653b1318da0";
  }

}
