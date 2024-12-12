(ns aoc.y2024.d12-test
  (:require [aoc.util :as u]
            [aoc.y2024.d12 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 12 "example"))

(def input (u/input 2024 12))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      (u/input 2024 12 "p1.example1") 140
                      (u/input 2024 12 "p1.example2") 772
                      example-input 1930
                      input 1415378))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      (u/input 2024 12 "p1.example1") 80
                      (u/input 2024 12 "p1.example2") 436
                      (u/input 2024 12 "p2.example1") 236
                      (u/input 2024 12 "p2.example2") 368
                      example-input 1206
                      #_#_input 0))
