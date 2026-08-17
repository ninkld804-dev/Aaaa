cmake_minimum_required(VERSION 3.22.1)

project("tank_physics_engine" LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(tank_physics_engine STATIC
    tank_physics_engine.cpp
    tank_physics_engine.hpp
)

target_include_directories(tank_physics_engine PUBLIC ${CMAKE_CURRENT_SOURCE_DIR})
