(ns aoc.y2022.d05-test
  (:require [aoc.util :as u]
            [aoc.y2022.d05 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 5 "example"))

(def input (u/input 2022 5))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input "CMZ"
                      input "FWSHSPJWM"))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input "MCD"
                      input "PWPWHGFZS"))
