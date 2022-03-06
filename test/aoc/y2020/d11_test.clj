(ns aoc.y2020.d11-test
  (:require [aoc.y2020.d11 :refer [part-1 part-2]]
            [clojure.java.io :as io]
            [clojure.test :refer :all]))

(def example-input "L.LL.LL.LL
LLLLLLL.LL
L.L.L..L..
LLLL.LL.LL
L.LL.LL.LL
L.LLLLL.LL
..L.L.....
LLLLLLLLLL
L.LLLLLL.L
L.LLLLL.LL")

(deftest part-1-test
  (testing "example input"
    (is (= 37 (part-1 example-input))))
  (comment
    (testing "input"
      (is (= 2166 (part-1 (slurp (io/resource "day-11.txt"))))))))

(deftest part-2-test
  (testing "example input"
    (is (= 26 (part-2 example-input))))
  (comment
    (testing "input"
      (is (= 1955 (part-2 (slurp (io/resource "day-11.txt"))))))))
