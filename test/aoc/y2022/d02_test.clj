(ns aoc.y2022.d02-test
  (:require [aoc.util :as u]
            [aoc.y2022.d02 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 2 "example"))

(def input (u/input 2022 2))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 15
                      input 12276))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 12
                      input 9975))
