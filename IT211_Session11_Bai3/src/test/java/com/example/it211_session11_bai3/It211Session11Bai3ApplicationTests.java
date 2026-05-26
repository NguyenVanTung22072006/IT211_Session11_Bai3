package com.example.it211_session11_bai3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class It211Session11Bai3ApplicationTests {

    @Mock
    private It211Session11Bai3Application.ProductRepository productRepository;

    @Mock
    private It211Session11Bai3Application.CartRepository cartRepository;
    private It211Session11Bai3Application shoppingCartService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        shoppingCartService = new It211Session11Bai3Application(productRepository, cartRepository);
    }

    @Test
    void shouldAddProductToCartSuccessfully() {
        It211Session11Bai3Application.Product product = new It211Session11Bai3Application.Product("P1", 10, 100);
        It211Session11Bai3Application.ShoppingCart cart = new It211Session11Bai3Application.ShoppingCart("U1");
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("U1")).thenReturn(Optional.of(cart));
        shoppingCartService.addProductToCart("U1", "P1", 2);
        verify(cartRepository).save(cart);
        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void shouldCreateCartAutomatically() {
        It211Session11Bai3Application.Product product = new It211Session11Bai3Application.Product("P1", 10, 100);
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("U1")).thenReturn(Optional.empty());
        shoppingCartService.addProductToCart("U1", "P1", 1);
        verify(cartRepository).save(any());
    }

    @Test
    void shouldThrowWhenProductNotFound() {
        when(productRepository.findById("P1")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> shoppingCartService.addProductToCart("U1", "P1", 2))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Product not found");
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenQuantityInvalid() {
        assertThatThrownBy(() -> shoppingCartService.addProductToCart("U1", "P1", 0))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Quantity must be greater than 0");
    }

    @Test
    void shouldThrowWhenInsufficientStock() {
        It211Session11Bai3Application.Product product = new It211Session11Bai3Application.Product("P1", 2, 100);
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        assertThatThrownBy(() -> shoppingCartService.addProductToCart("U1", "P1", 5))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Insufficient stock");
    }

    @Test
    void shouldUpdateQuantitySuccessfully() {
        It211Session11Bai3Application.Product product = new It211Session11Bai3Application.Product("P1", 10, 200);
        It211Session11Bai3Application.ShoppingCart cart = new It211Session11Bai3Application.ShoppingCart("U1");
        cart.getItems().add(new It211Session11Bai3Application.CartItem("P1", 2, 100));
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("U1")).thenReturn(Optional.of(cart));
        shoppingCartService.updateProductQuantity("U1", "P1", 5);
        ArgumentCaptor<It211Session11Bai3Application.ShoppingCart> captor = ArgumentCaptor.forClass(
                It211Session11Bai3Application.ShoppingCart.class);
        verify(cartRepository).save(captor.capture());
        It211Session11Bai3Application.CartItem item = captor.getValue().getItems().get(0);
        assertThat(item.getQuantity()).isEqualTo(5);
        assertThat(item.getPrice()).isEqualTo(200);
    }

    @Test
    void shouldFailWhenStockReducedByAnotherUser() {
        It211Session11Bai3Application.Product product = new It211Session11Bai3Application.Product("P1", 2, 100);
        It211Session11Bai3Application.ShoppingCart cart = new It211Session11Bai3Application.ShoppingCart("U1");
        cart.getItems().add(new It211Session11Bai3Application.CartItem("P1", 5, 100));
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("U1")).thenReturn(Optional.of(cart));
        assertThatThrownBy(() -> shoppingCartService.updateProductQuantity("U1", "P1", 7))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Insufficient stock");
    }

    @Test
    void shouldRemoveProductSuccessfully() {
        It211Session11Bai3Application.ShoppingCart cart = new It211Session11Bai3Application.ShoppingCart("U1");
        cart.getItems().add(new It211Session11Bai3Application.CartItem("P1", 2, 100));
        when(cartRepository.findByUserId("U1")).thenReturn(Optional.of(cart));
        shoppingCartService.removeProductFromCart("U1", "P1");
        assertThat(cart.getItems()).isEmpty();
        verify(cartRepository).save(cart);
    }

    @Test
    void shouldRemoveEvenWhenProductDeleted() {
        It211Session11Bai3Application.ShoppingCart cart = new It211Session11Bai3Application.ShoppingCart("U1");
        cart.getItems().add(new It211Session11Bai3Application.CartItem("P1", 1, 100));
        when(cartRepository.findByUserId("U1")).thenReturn(Optional.of(cart));
        when(productRepository.findById("P1")).thenReturn(Optional.empty());
        shoppingCartService.removeProductFromCart("U1", "P1");
        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    void shouldThrowWhenItemNotFound() {
        It211Session11Bai3Application.Product product = new It211Session11Bai3Application.Product("P1", 10, 100);
        It211Session11Bai3Application.ShoppingCart cart = new It211Session11Bai3Application.ShoppingCart("U1");
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("U1")).thenReturn(Optional.of(cart));
        assertThatThrownBy(() -> shoppingCartService.updateProductQuantity("U1", "P1", 2))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Item not found in cart");
    }
}