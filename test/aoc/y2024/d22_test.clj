(ns aoc.y2024.d22-test
  (:require [aoc.util :as u]
            [aoc.y2024.d22 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest is]]))

(def input (u/input 2024 22))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      (u/input 2024 22 "example1") 37327623
                      input 20441185092))

(deftest part-2-test
  (is (= 23 (part-2 (u/input 2024 22 "example2")))))

(deftest ^:slow part-2-test-frd
  (is (= 2268 (part-2 input))))

