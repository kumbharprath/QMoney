
package com.crio.warmup.stock.portfolio;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;

import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.quotes.StockQuoteServiceFactory;
import com.crio.warmup.stock.quotes.StockQuotesService;
import com.crio.warmup.stock.quotes.TiingoService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl implements PortfolioManager {

  private RestTemplate restTemplate;
  private StockQuotesService stockQuoteService;

  // Caution: Do not delete or modify the constructor, or else your build will break!
  // This is absolutely necessary for backward compatibility
  protected PortfolioManagerImpl(StockQuotesService stockQuoteService) {
    this.stockQuoteService = stockQuoteService;
  }
  protected PortfolioManagerImpl(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }
  

  //TODO: CRIO_TASK_MODULE_REFACTOR
  // 1. Now we want to convert our code into a module, so we will not call it from main anymore.
  //    Copy your code from Module#3 PortfolioManagerApplication#calculateAnnualizedReturn
  //    into #calculateAnnualizedReturn function here and ensure it follows the method signature.
  // 2. Logic to read Json file and convert them into Objects will not be required further as our
  //    clients will take care of it, going forward.

  // Note:
  // Make sure to exercise the tests inside PortfolioManagerTest using command below:
  // ./gradlew test --tests PortfolioManagerTest

  //CHECKSTYLE:OFF

  public static AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {
      double totalReturns = (sellPrice - buyPrice) / buyPrice;

      LocalDate startDate = trade.getPurchaseDate();
      double totalNumYears = ChronoUnit.DAYS.between(startDate, endDate) / 365.24;

      double annualizedReturns = Math.pow((1 + totalReturns), (1.0 / totalNumYears)) - 1;

      return new AnnualizedReturn(trade.getSymbol(), annualizedReturns, totalReturns);
  }

  static Double getOpeningPriceOnStartDate(List<Candle> candles) {
    return candles.get(0).getOpen();
  }


  public static Double getClosingPriceOnEndDate(List<Candle> candles) {
    if (candles == null || candles.size() == 0) {
      // Handle the case of an empty or null array, e.g., throw an exception
      throw new IllegalArgumentException("Candles list cannot be null or empty.");
    }
     return candles.get(candles.size()-1).getClose();
  }

  @Override
  public List<AnnualizedReturn> calculateAnnualizedReturn(List<PortfolioTrade> portfolioTrades,
  LocalDate endDate) throws JsonProcessingException{

     List<AnnualizedReturn> annualizedReturns = new ArrayList<>();

     for(PortfolioTrade trade: portfolioTrades){
        List<Candle> candles = getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), endDate);

        double buyPrice = getOpeningPriceOnStartDate(candles);
        double sellPrice = getClosingPriceOnEndDate(candles);

        AnnualizedReturn annualizedReturn = calculateAnnualizedReturns(endDate, trade, buyPrice, sellPrice);
        annualizedReturns.add(annualizedReturn);
     }
     annualizedReturns.sort(getComparator());
     return annualizedReturns;
  }


  private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Extract the logic to call Tiingo third-party APIs to a separate function.
  //  Remember to fill out the buildUri function and use that.

  public List<Candle> readStockCandles(String uri) {
    TiingoCandle[] candles = restTemplate.getForObject(uri, TiingoCandle[].class);
    if (candles == null) {
      throw new RuntimeException("No data returned from Tiingo API for symbol: " + uri);
    }
    return Arrays.asList(candles);
  }

  public static String getToken(){
    return "a27084c84482e34ce8221648583213faaef0341d";
  }

  // public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
  //     throws JsonProcessingException {
  //       String url = buildUri(symbol, from, to);
  //       return readStockCandles(url);
  // }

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


  // ¶TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Modify the function #getStockQuote and start delegating to calls to
  //  stockQuoteService provided via newly added constructor of the class.
  //  You also have a liberty to completely get rid of that function itself, however, make sure
  //  that you do not delete the #getStockQuote function.
  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException {
        
        return stockQuoteService.getStockQuote(symbol, from, to);
  }

}
