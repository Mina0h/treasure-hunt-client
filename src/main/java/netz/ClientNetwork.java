package netz;

import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import messagesbase.ResponseEnvelope;
import messagesbase.UniquePlayerIdentifier;
import messagesbase.messagesfromclient.ERequestState;
import messagesbase.messagesfromclient.PlayerHalfMap;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromclient.PlayerMove;
import messagesbase.messagesfromclient.PlayerRegistration;
import messagesbase.messagesfromserver.GameState;
import reactor.core.publisher.Mono;

public class ClientNetwork {
	private WebClient baseWebClient;
	private String gameId;
	private String playerId;
	private String baseUrlString;
	
	public static final long QUERY_INTERVAL = 400;
	private long lastStateQueryTime = 0;
	
	private static Logger logger = LoggerFactory.getLogger(ClientNetwork.class);

	public ClientNetwork(String gameId) {
		this.gameId = gameId;
	}
	
	public void initializeGame(String serverBaseUrl) {
		this.baseUrlString = serverBaseUrl + "/games";
		baseWebClient = WebClient.builder().baseUrl(baseUrlString)
				.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML_VALUE) // we send XML (cf. network protocol)
				.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_XML_VALUE) // we receive XML (cf. network protocol)
				.build();
	}
	
	public UniquePlayerIdentifier registerPlayer(PlayerRegistration playerReg) {
		if(playerReg == null) {
			logger.error("Error: PlayerRegistration cannot be null!");
			throw new IllegalArgumentException("Error: PlayerRegistration cannot be null!");
		}
		
		waitForServerQuery();
	
		String uri = "/" + gameId + "/players";
		ResponseEnvelope<Object> resultReg = sendRequest(HttpMethod.POST, uri, playerReg);
		
		if (resultReg.getState() == ERequestState.Error) {
			logger.error("🚨 Client error, received message: " + resultReg.getExceptionMessage());
			throw new RuntimeException(resultReg.getExceptionMessage());
		} else {
			resultReg.getData().ifPresent(System.out::println);
			
			playerId =  ((UniquePlayerIdentifier) resultReg.getData().get()).getUniquePlayerID();	
			logger.info("✅ Player successfully registered : " + playerId + " 🎉");
		}
		return (UniquePlayerIdentifier) resultReg.getData().get();
	}
	
	public void sendHalfMap(Collection<PlayerHalfMapNode> halfMapNodes) {
		PlayerHalfMap playerHalfMap = new PlayerHalfMap(playerId, halfMapNodes);
		
		String uri = "/" + gameId + "/halfmaps";
		ResponseEnvelope<Object> resultReg = sendRequest(HttpMethod.POST, uri, playerHalfMap);
		
		if (resultReg.getState() == ERequestState.Error) {
			throw new IllegalArgumentException("🚨Error while sending the HalfMap!" + resultReg.getExceptionMessage());
	    } else {
	        logger.info("✅ HalfMap successfully sent to server!");
	    }
	}
	
	public GameState getLatestGameState() {
		waitForServerQuery();
		
        Mono<ResponseEnvelope<GameState>> call = baseWebClient
            .method(HttpMethod.GET)
            .uri("/" + gameId + "/states/" + playerId)
            .retrieve()
            .bodyToMono(new ParameterizedTypeReference<ResponseEnvelope<GameState>>() {});
        ResponseEnvelope<GameState> res = call.block();
        if (res.getState() == ERequestState.Error) {
            throw new RuntimeException(res.getExceptionMessage());
        }
        lastStateQueryTime = System.currentTimeMillis();
        return res.getData().get();
	}
	
	public void sendMove(PlayerMove move) {
		String uri = "/" + gameId + "/moves";
		ResponseEnvelope<Object> resultReg = sendRequest(HttpMethod.POST, uri, move);
		if (resultReg.getState() == ERequestState.Error) {
	        logger.debug("🚨Error while sending the Move!" + resultReg.getExceptionMessage());
	    } else {
	        logger.debug("✅ Move successfully sent!");
	    }
	}
	
	private void waitForServerQuery() {
		long now = System.currentTimeMillis();
		long timeIntervall = now - lastStateQueryTime;
		
		if(timeIntervall < QUERY_INTERVAL) {
			try {
				Thread.sleep(QUERY_INTERVAL - timeIntervall);
			} catch (InterruptedException e) {}
			now = System.currentTimeMillis();
		}
		lastStateQueryTime = now;
	}

	private <T> ResponseEnvelope<T> sendRequest(HttpMethod httpMethod, String uri, Object body){
		Mono<ResponseEnvelope<T>> response = baseWebClient
				.method(httpMethod)
				.uri(uri).header("accept", "application/xml")
				.body(BodyInserters.fromValue(body))
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<ResponseEnvelope<T>>() {});
		
		ResponseEnvelope<T> resultReg = response.block();
		lastStateQueryTime = System.currentTimeMillis();
		return resultReg;
	}
}
