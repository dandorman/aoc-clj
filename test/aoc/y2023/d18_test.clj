(ns aoc.y2023.d18-test
  (:require [aoc.util :as u]
            [aoc.y2023.d18 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 18 "example"))

(def input (u/input 2023 18))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 62
                      input 66993))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 952408144115
                      input 177243763226648))
