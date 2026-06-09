package com.example.demo.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.example.demo.entities.Admin;
import com.example.demo.entities.Orders;
import com.example.demo.entities.Product;
import com.example.demo.entities.User;
import com.example.demo.repositories.AdminRepository;
import com.example.demo.repositories.OrderRepository;
import com.example.demo.repositories.ProductRepository;
import com.example.demo.repositories.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
public class UserServicesTest {

    @Autowired
    private UserServices userServices;

    @Autowired
    private AdminServices adminServices;

    @Autowired
    private OrderServices orderServices;

    @Autowired
    private ProductServices productServices;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private AdminRepository adminRepository;

    @MockBean
    private OrderRepository orderRepository;

    @MockBean
    private ProductRepository productRepository;

    // UserServices tests

    @Test
    public void testGetAllUser() {
        User u1 = new User();
        u1.setU_id(1);
        u1.setUemail("a@x.com");
        User u2 = new User();
        u2.setU_id(2);
        u2.setUemail("b@x.com");
        when(userRepository.findAll()).thenReturn(Arrays.asList(u1, u2));
        List<User> result = userServices.getAllUser();
        assertEquals(2, result.size());
        assertEquals("a@x.com", result.get(0).getUemail());
    }

    @Test
    public void testGetUserById() {
        User u = new User();
        u.setU_id(5);
        u.setUemail("id@x.com");
        when(userRepository.findById(5)).thenReturn(Optional.of(u));
        User result = userServices.getUser(5);
        assertEquals(5, result.getU_id());
        assertEquals("id@x.com", result.getUemail());
    }

    @Test
    public void testGetUserByEmail() {
        User u = new User();
        u.setU_id(7);
        u.setUemail("email@x.com");
        when(userRepository.findUserByUemail("email@x.com")).thenReturn(u);
        User result = userServices.getUserByEmail("email@x.com");
        assertEquals(7, result.getU_id());
        assertEquals("email@x.com", result.getUemail());
    }

    @Test
    public void testUpdateAddDeleteUserAndValidateLogin() {
        User u = new User();
        u.setU_id(0);
        u.setUemail("log@x.com");
        u.setUpassword("pwd");

        when(userRepository.save(any(User.class))).thenReturn(u);
        doNothing().when(userRepository).deleteById(9);

        // add
        userServices.addUser(u);
        verify(userRepository).save(any(User.class));

        // update - should set id and save
        userServices.updateUser(u, 9);
        assertEquals(9, u.getU_id());
        verify(userRepository).save(any(User.class));

        // delete
        userServices.deleteUser(9);
        verify(userRepository).deleteById(9);

        // validate true
        User good = new User();
        good.setUemail("good@x.com");
        good.setUpassword("secret");
        when(userRepository.findAll()).thenReturn(Arrays.asList(null, good));
        assertTrue(userServices.validateLoginCredentials("good@x.com", "secret"));

        // validate false
        User other = new User();
        other.setUemail("other@x.com");
        other.setUpassword("nop");
        when(userRepository.findAll()).thenReturn(Collections.singletonList(other));
        assertFalse(userServices.validateLoginCredentials("no@x.com", "nope"));
    }

    // AdminServices tests

    @Test
    public void testGetAllAndGetAdmin() {
        Admin a = new Admin();
        a.setAdminId(11);
        a.setAdminEmail("ad@x.com");
        when(adminRepository.findAll()).thenReturn(Arrays.asList(a));
        List<Admin> list = adminServices.getAll();
        assertEquals(1, list.size());
        when(adminRepository.findById(11)).thenReturn(Optional.of(a));
        Admin got = adminServices.getAdmin(11);
        assertEquals(11, got.getAdminId());
    }

    @Test
    public void testAdminUpdateDeleteAddAndValidate() {
        Admin target = new Admin();
        target.setAdminId(20);
        target.setAdminEmail("target@x.com");
        target.setAdminPassword("pw");

        Admin toSave = new Admin();
        toSave.setAdminId(20);
        toSave.setAdminEmail("target@x.com");
        toSave.setAdminPassword("pw");

        when(adminRepository.findAll()).thenReturn(Arrays.asList(target));
        when(adminRepository.save(any(Admin.class))).thenReturn(toSave);
        // update should detect matching id and call save
        adminServices.update(toSave, 20);
        verify(adminRepository).save(any(Admin.class));

        // update with no matching id - should not call save (we set findAll to empty)
        when(adminRepository.findAll()).thenReturn(Arrays.asList());
        adminServices.update(toSave, 99);

        // delete
        doNothing().when(adminRepository).deleteById(20);
        adminServices.delete(20);
        verify(adminRepository).deleteById(20);

        // add
        when(adminRepository.save(any(Admin.class))).thenReturn(toSave);
        adminServices.addAdmin(toSave);
        verify(adminRepository).save(any(Admin.class));

        // validate true
        when(adminRepository.findByAdminEmail("target@x.com")).thenReturn(target);
        assertTrue(adminServices.validateAdminCredentials("target@x.com", "pw"));

        // validate false - null
        when(adminRepository.findByAdminEmail("no@x.com")).thenReturn(null);
        assertFalse(adminServices.validateAdminCredentials("no@x.com", "x"));
    }

    // OrderServices tests

    @Test
    public void testOrderOperations() {
        Orders o = new Orders();
        o.setoId(1);
        when(orderRepository.findAll()).thenReturn(Arrays.asList(o));
        List<Orders> list = orderServices.getOrders();
        assertEquals(1, list.size());

        when(orderRepository.save(any(Orders.class))).thenReturn(o);
        Orders newOrder = new Orders();
        newOrder.setoId(0);
        orderServices.saveOrder(newOrder);
        verify(orderRepository).save(any(Orders.class));

        // updateOrder sets id and saves
        when(orderRepository.save(any(Orders.class))).thenReturn(newOrder);
        orderServices.updateOrder(5, newOrder);
        assertEquals(5, newOrder.getoId());
        verify(orderRepository).save(any(Orders.class));

        // delete
        doNothing().when(orderRepository).deleteById(5);
        orderServices.deleteOrder(5);
        verify(orderRepository).deleteById(5);

        // getOrdersForUser
        User u = new User();
        u.setU_id(2);
        when(orderRepository.findOrdersByUser(u)).thenReturn(Arrays.asList(o));
        List<Orders> userOrders = orderServices.getOrdersForUser(u);
        assertEquals(1, userOrders.size());
    }

    // ProductServices tests

    @Test
    public void testProductAddGetAllAndGetByName() {
        Product p = new Product();
        p.setPid(3);
        p.setPname("Widget");
        when(productRepository.save(any(Product.class))).thenReturn(p);
        productServices.addProduct(p);
        verify(productRepository).save(any(Product.class));

        when(productRepository.findAll()).thenReturn(Arrays.asList(p));
        List<Product> products = productServices.getAllProducts();
        assertEquals(1, products.size());

        when(productRepository.findByPname("Widget")).thenReturn(p);
        Product found = productServices.getProductByName("Widget");
        assertEquals("Widget", found.getPname());

        when(productRepository.findByPname("Nope")).thenReturn(null);
        Product notFound = productServices.getProductByName("Nope");
        assertEquals(null, notFound);
    }

    @Test
    public void testProductGetUpdateDeleteBranches() {
        Product prod = new Product();
        prod.setPid(10);
        prod.setPname("Gadget");

        // getProduct
        when(productRepository.findById(10)).thenReturn(Optional.of(prod));
        Product got = productServices.getProduct(10);
        assertEquals(10, got.getPid());

        // updateproduct when ids match -> save called
        Product newProd = new Product();
        newProd.setPid(0);
        when(productRepository.findById(10)).thenReturn(Optional.of(prod));
        when(productRepository.save(any(Product.class))).thenReturn(newProd);
        productServices.updateproduct(newProd, 10);
        // newProd pid should have been set to 10
        assertEquals(10, newProd.getPid());
        verify(productRepository).save(any(Product.class));

        // updateproduct when ids do not match -> no save
        Product different = new Product();
        different.setPid(0);
        Product existing = new Product();
        existing.setPid(999);
        when(productRepository.findById(8)).thenReturn(Optional.of(existing));
        productServices.updateproduct(different, 8);
        // since existing pid != 8, save should not be called for this scenario beyond previous verifications

        // deleteProduct
        doNothing().when(productRepository).deleteById(10);
        productServices.deleteProduct(10);
        verify(productRepository).deleteById(10);
    }
}