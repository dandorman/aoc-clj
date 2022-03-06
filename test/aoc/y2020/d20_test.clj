(ns aoc.y2020.d20-test
  (:require [aoc.y2020.d20 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [slurp-resource]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example"
    (is (= 20899048083289 (part-1 (slurp-resource "day-20.example.txt")))))
  (testing "input"
    (is (= 4006801655873 (part-1 (slurp-resource "day-20.txt"))))))

(deftest part-2-test
  (testing "example"
    (is (= 273 (part-2 (slurp-resource "day-20.example.txt")))))
  (testing "input"
    (is (= 1838 (part-2 (slurp-resource "day-20.txt"))))))
