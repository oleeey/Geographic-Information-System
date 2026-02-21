package at.tugraz.oop2;

import at.tugraz.oop2.exceptions.*;
import at.tugraz.oop2.responses.RestErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.UnsatisfiedServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.NoSuchElementException;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 18.10.2025 08:19
 */
@Slf4j
@ControllerAdvice
public class MapExceptionHandler {

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseBody
    public RestErrorResponse handleNoSuchElementException(NoSuchElementException ex) {
        log.debug("handleNoSuchElementException(NoSuchElementException)", ex);
        return new RestErrorResponse("No such element.");
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseBody
    public RestErrorResponse handleNoHandlerFoundException(NoHandlerFoundException ex) {
        log.debug("handleNoHandlerFoundException(NoHandlerFoundException)", ex);
        return new RestErrorResponse("No handler found for the requested URL.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MalformedBoundingBoxException.class)
    @ResponseBody
    public RestErrorResponse handleMalformedBoundingBoxException(MalformedBoundingBoxException ex) {
        log.debug("handleMalformedBoundingBoxException(MalformedBoundingBoxException)", ex);
        return new RestErrorResponse("The provided bounding box is malformed.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MalformedCoordinatesException.class)
    @ResponseBody
    public RestErrorResponse handleMalformedCoordinatesException(MalformedCoordinatesException ex) {
        log.debug("handleMalformedCoordinatesException(MalformedCoordinatesException)", ex);
        return new RestErrorResponse("The provided coordinates are malformed.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(NegativeIdException.class)
    @ResponseBody
    public RestErrorResponse handleNegativeIdException(NegativeIdException ex) {
        log.debug("handleNegativeIdException(NegativeIdException)", ex);
        return new RestErrorResponse("The id cannot be negative.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(NegativeRadiusException.class)
    @ResponseBody
    public RestErrorResponse handleNegativeRadiusException(NegativeRadiusException ex) {
        log.debug("handleNegativeRadiusException(NegativeRadiusException)", ex);
        return new RestErrorResponse("The radius cannot be negative.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseBody
    public RestErrorResponse handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        log.debug("handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException)", ex);
        return new RestErrorResponse("The provided type is mismatch.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MalformedFilterException.class)
    @ResponseBody
    public RestErrorResponse handleMalformedFilterException(MalformedFilterException ex) {
        log.debug("handleMalformedFilterException(MalformedFilterException)", ex);
        return new RestErrorResponse("No valid spatial filter recognized.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ZoomOutOfBoundsException.class)
    @ResponseBody
    public RestErrorResponse handleZoomOutOfBoundsException(ZoomOutOfBoundsException ex) {
        log.debug("handleZoomOutOfBoundsException(ZoomOutOfBoundsException)", ex);
        return new RestErrorResponse("The provided zoom is outside the valid range.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(TileOutOfBoundsException.class)
    @ResponseBody
    public RestErrorResponse handleTileOutOfBoundsException(TileOutOfBoundsException ex) {
        log.debug("handleTileOutOfBoundsException(TileOutOfBoundsException)", ex);
        return new RestErrorResponse("The provided tile position is outside the valid range.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InvalidGridParameterException.class)
    @ResponseBody
    public RestErrorResponse handleInvalidGridParameterException(InvalidGridParameterException ex) {
        log.debug("handleInvalidGridParameterException(InvalidGridParameterException)", ex);
        return new RestErrorResponse("The provided grid parameter is invalid.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InvalidMaxScalingParameterException.class)
    @ResponseBody
    public RestErrorResponse handleInvalidMaxScalingParameterException(InvalidMaxScalingParameterException ex) {
        log.debug("handleInvalidMaxScalingParameterException(InvalidMaxScalingParameterException)", ex);
        return new RestErrorResponse("The provided maxScaling parameter is invalid.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseBody
    public RestErrorResponse handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        log.debug("HttpMessageNotReadableException(HttpMessageNotReadableException)", ex);
        return new RestErrorResponse("The message is not readable.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(NullPointerException.class)
    @ResponseBody
    public RestErrorResponse handleNullPointerException(NullPointerException ex) {
        log.debug("NullPointerException(NullPointerException)", ex);
        return new RestErrorResponse("The provided argument is null.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    public RestErrorResponse handleIllegalArgumentException(IllegalArgumentException ex) {
        log.debug("IllegalArgumentException(IllegalArgumentException)", ex);
        return new RestErrorResponse("Illegal argument.");
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(ServerException.class)
    @ResponseBody
    public RestErrorResponse handleServerException(ServerException ex) {
        log.debug("ServerException(ServerException)", ex);
        return new RestErrorResponse("The server returned an error.");
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public RestErrorResponse handleRuntimeException(RuntimeException ex) {
        log.debug("RuntimeException(RuntimeException)", ex);
        return new RestErrorResponse("The server returned an error.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseBody
    public RestErrorResponse handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        log.debug("MissingServletRequestParameterException(MissingServletRequestParameterException)", ex);
        return new RestErrorResponse("The request parameter is missing.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(UnsatisfiedServletRequestParameterException.class)
    @ResponseBody
    public RestErrorResponse handleUnsatisfiedServletRequestParameterException(UnsatisfiedServletRequestParameterException ex) {
        log.debug("UnsatisfiedServletRequestParameterException(UnsatisfiedServletRequestParameterException)", ex);
        return new RestErrorResponse("The request parameter is missing.");
    }
}
