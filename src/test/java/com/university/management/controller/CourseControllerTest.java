package com.university.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.management.dto.request.CreateCourseRequest;
import com.university.management.dto.response.CourseResponse;
import com.university.management.service.CourseService;
import com.university.management.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService courseService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateCourse() throws Exception {
        CreateCourseRequest request = new CreateCourseRequest();
        request.setCourseCode("CS101");
        request.setCourseName("Introduction to Computer Science");
        request.setCredits(3);
        request.setCapacity(30);
        request.setSemester("FALL");
        request.setAcademicYear(2024);
        request.setProfessorId(1L);
        request.setDepartmentId(1L);

        CourseResponse response = CourseResponse.builder()
                .id(Long.valueOf(1))              // Change this
                .courseCode("CS101")
                .courseName("Introduction to Computer Science")
                .credits(Integer.valueOf(3))      // Change this
                .capacity(Integer.valueOf(30))    // Change this
                .currentEnrollment(Integer.valueOf(0))  // Change this
                .availableSeats(Integer.valueOf(30))    // Change this
                .semester("FALL")
                .academicYear(Integer.valueOf(2024))    // Change this
                .professorId(Long.valueOf(1))     // Change this
                .departmentId(Long.valueOf(1))    // Change this
                .build();

        when(courseService.createCourse(any(CreateCourseRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/courses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.courseCode").value("CS101"))
                .andExpect(jsonPath("$.courseName").value("Introduction to Computer Science"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetCourseById() throws Exception {
        CourseResponse response = CourseResponse.builder()
                .id(Long.valueOf(1))           // Change this
                .courseCode("CS101")
                .courseName("Introduction to Computer Science")
                .credits(Integer.valueOf(3))   // Change this
                .capacity(Integer.valueOf(30)) // Change this
                .build();

        when(courseService.getCourseById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.courseCode").value("CS101"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllCourses() throws Exception {
        List<CourseResponse> courses = Arrays.asList(
                CourseResponse.builder()
                        .id(Long.valueOf(1))        // Change this
                        .courseCode("CS101")
                        .courseName("Intro to CS")
                        .build(),
                CourseResponse.builder()
                        .id(Long.valueOf(2))        // Change this
                        .courseCode("CS102")
                        .courseName("Data Structures")
                        .build()
        );

        when(courseService.getAllCourses()).thenReturn(courses);

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testSearchCourses() throws Exception {
        List<CourseResponse> courses = Arrays.asList(
                CourseResponse.builder()
                        .id(Long.valueOf(1))        // Change this
                        .courseCode("CS101")
                        .courseName("Introduction to CS")
                        .build()
        );

        when(courseService.searchCourses("CS101")).thenReturn(courses);

        mockMvc.perform(get("/api/courses?search=CS101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}