(ns aoc.y2023.d05-test
  (:require [aoc.util :as u]
            [aoc.y2023.d05 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 5 "example"))

(def input (u/input 2023 5))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 35
                      input 382895070))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 46
                      input 17729182))
